package lk.rl.tutes;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
/** Stores gateway reference + status only. NEVER card numbers or CVV. */
@Entity @Table(name="payment_transactions", uniqueConstraints=@UniqueConstraint(columnNames="gatewayPaymentId"))
public class PaymentTransaction {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  public Long orderId, studentId;
  public String gatewayPaymentId; // PayHere payment_id (unique => no duplicate processing)
  public String method;
  public int statusCode; public String status;
  @Column(precision=10,scale=2) public BigDecimal amount;
  public LocalDateTime paidAt = LocalDateTime.now();
}
