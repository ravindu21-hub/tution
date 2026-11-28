package lk.rl.tutes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
@Service
public class PayHereService {
  @Value("${payhere.merchant-id}") String merchantId;
  @Value("${payhere.merchant-secret}") String secret;
  static String md5Upper(String s){
    try{ return HexFormat.of().withUpperCase().formatHex(MessageDigest.getInstance("MD5").digest(s.getBytes(StandardCharsets.UTF_8))); }
    catch(Exception e){ throw new IllegalStateException(e); }
  }
  static String fmt(BigDecimal a){ return a.setScale(2, RoundingMode.HALF_UP).toPlainString(); }
  /** Hash for checkout form: md5(merchant_id + order_id + amount + currency + md5(secret)) */
  String checkoutHash(String orderId, BigDecimal amount){
    return md5Upper(merchantId + orderId + fmt(amount) + "LKR" + md5Upper(secret));
  }
  /** Verify notify signature: md5(merchant_id + order_id + payhere_amount + payhere_currency + status_code + md5(secret)) */
  boolean validNotify(String mid, String orderId, String amount, String currency, String status, String sig){
    if(!merchantId.equals(mid) || sig==null) return false;
    String expected = md5Upper(mid + orderId + amount + currency + status + md5Upper(secret));
    return MessageDigest.isEqual(expected.getBytes(), sig.toUpperCase().getBytes());
  }
}
