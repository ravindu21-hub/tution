package lk.rl.tutes;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@RestController @RequestMapping("/api/admin/payments") @PreAuthorize("hasRole('ADMIN')")
public class AdminPaymentController {
  private final TxRepo txs; AdminPaymentController(TxRepo t){ txs=t; }
  private List<PaymentTransaction> range(LocalDate from, LocalDate to, String status){
    return txs.findByPaidAtBetweenOrderByPaidAtDesc(from.atStartOfDay(), to.plusDays(1).atStartOfDay()).stream()
      .filter(t -> status==null || status.equalsIgnoreCase(t.status)).toList();
  }
  @GetMapping public Map<String,Object> list(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to, @RequestParam(required=false) String status){
    List<PaymentTransaction> l = range(from,to,status);
    BigDecimal revenue = range(from,to,"SUCCESS").stream().map(t->t.amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    return Map.of("transactions", l, "totalRevenue", revenue);
  }
  @GetMapping(value="/export", produces="text/csv")
  public ResponseEntity<String> export(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to, @RequestParam(required=false) String status){
    StringBuilder sb = new StringBuilder("transaction_id,order_id,student_id,gateway_ref,method,amount,status,date\n");
    for(PaymentTransaction t : range(from,to,status))
      sb.append(t.id).append(',').append(t.orderId).append(',').append(t.studentId).append(',').append(t.gatewayPaymentId).append(',')
        .append(t.method).append(',').append(t.amount).append(',').append(t.status).append(',').append(t.paidAt).append('\n');
    return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=payments.csv").body(sb.toString());
  }
}
