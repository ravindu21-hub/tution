package lk.rl.tutes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;
@RestController @RequestMapping("/api")
public class CheckoutController {
  record CheckoutReq(List<Long> tuteIds, String firstName, String lastName, String email, String phone, String address, String city){}
  private final TuteRepo tutes; private final OrderRepo orders; private final OrderItemRepo items;
  private final PurchaseRepo purchases; private final TxRepo txs; private final PayHereService ph;
  @Value("${payhere.merchant-id}") String mid; @Value("${payhere.checkout-url}") String checkoutUrl;
  @Value("${payhere.notify-url}") String notifyUrl; @Value("${payhere.return-url}") String returnUrl; @Value("${payhere.cancel-url}") String cancelUrl;
  CheckoutController(TuteRepo t, OrderRepo o, OrderItemRepo i, PurchaseRepo p, TxRepo x, PayHereService s){ tutes=t; orders=o; items=i; purchases=p; txs=x; ph=s; }

  /** Creates a PENDING order using SERVER-SIDE prices (client prices are never trusted) and returns the PayHere form. */
  @PostMapping("/checkout") @Transactional
  public Map<String,String> checkout(@RequestBody CheckoutReq req, Authentication a){
    Long sid = Long.valueOf(a.getName());
    List<Tute> list = tutes.findAllById(new HashSet<>(req.tuteIds())).stream()
        .filter(t -> t.published && !t.free && !purchases.existsByStudentIdAndTuteId(sid, t.id)).toList();
    if(list.isEmpty()) throw new IllegalArgumentException("Nothing to purchase");
    BigDecimal total = list.stream().map(t -> t.price).reduce(BigDecimal.ZERO, BigDecimal::add);
    Orders o = new Orders(); o.studentId = sid; o.total = total; o = orders.save(o);
    for(Tute t : list){ OrderItem i = new OrderItem(); i.orderId=o.id; i.tuteId=t.id; i.title=t.title; i.price=t.price; items.save(i); }
    Map<String,String> f = new LinkedHashMap<>();
    f.put("action", checkoutUrl); f.put("merchant_id", mid);
    f.put("return_url", returnUrl); f.put("cancel_url", cancelUrl); f.put("notify_url", notifyUrl);
    f.put("order_id", String.valueOf(o.id)); f.put("items", "RL.LK Tutes ("+list.size()+")");
    f.put("currency","LKR"); f.put("amount", PayHereService.fmt(total));
    f.put("first_name", req.firstName()); f.put("last_name", req.lastName()); f.put("email", req.email());
    f.put("phone", req.phone()); f.put("address", req.address()); f.put("city", req.city()); f.put("country","Sri Lanka");
    f.put("hash", ph.checkoutHash(String.valueOf(o.id), total));
    return f; // frontend auto-POSTs these fields to "action"
  }

  /** PayHere server-to-server notification. The ONLY place access is granted. Public endpoint, protected by signature. */
  @PostMapping("/payhere/notify") @Transactional
  public ResponseEntity<String> notify(@RequestParam Map<String,String> p){
    String orderId=p.get("order_id"), amt=p.get("payhere_amount"), cur=p.get("payhere_currency"), st=p.get("status_code");
    if(!ph.validNotify(p.get("merchant_id"), orderId, amt, cur, st, p.get("md5sig"))) return ResponseEntity.status(400).body("bad signature");
    Orders o = orders.findById(Long.valueOf(orderId)).orElse(null);
    if(o==null) return ResponseEntity.status(404).body("no order");
    String payId = p.get("payment_id");
    if(payId!=null && txs.existsByGatewayPaymentId(payId)) return ResponseEntity.ok("duplicate ignored"); // idempotent
    PaymentTransaction tx = new PaymentTransaction();
    tx.orderId=o.id; tx.studentId=o.studentId; tx.gatewayPaymentId=payId; tx.method=p.get("method");
    tx.statusCode=Integer.parseInt(st); tx.amount=new BigDecimal(amt);
    boolean ok = tx.statusCode==2 && "LKR".equals(cur) && new BigDecimal(amt).compareTo(o.total)==0 && o.status==Orders.Status.PENDING;
    tx.status = switch(tx.statusCode){ case 2->"SUCCESS"; case 0->"PENDING"; case -1->"CANCELLED"; case -2->"FAILED"; default->"CHARGEDBACK"; };
    txs.save(tx);
    if(ok){
      o.status = Orders.Status.PAID; orders.save(o);
      for(OrderItem i : items.findByOrderId(o.id)) if(!purchases.existsByStudentIdAndTuteId(o.studentId, i.tuteId)){
        StudentPurchase sp = new StudentPurchase(); sp.studentId=o.studentId; sp.tuteId=i.tuteId; sp.orderId=o.id; purchases.save(sp);
      }
    } else if(tx.statusCode<0 && o.status==Orders.Status.PENDING){
      o.status = tx.statusCode==-1 ? Orders.Status.CANCELLED : Orders.Status.FAILED; orders.save(o);
    }
    return ResponseEntity.ok("ok");
  }

  @GetMapping("/orders/mine") public List<Orders> myOrders(Authentication a){ return orders.findByStudentIdOrderByIdDesc(Long.valueOf(a.getName())); }
  @GetMapping("/orders/{id}/receipt")
  public Map<String,Object> receipt(@PathVariable Long id, Authentication a){
    Orders o = orders.findById(id).orElseThrow();
    if(!o.studentId.equals(Long.valueOf(a.getName()))) throw new org.springframework.security.access.AccessDeniedException("no");
    return Map.of("order", o, "items", items.findByOrderId(id), "payments", txs.findByStudentIdOrderByPaidAtDesc(o.studentId).stream().filter(t->id.equals(t.orderId)).toList());
  }
}
