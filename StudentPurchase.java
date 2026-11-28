package lk.rl.tutes;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="student_purchases", uniqueConstraints=@UniqueConstraint(columnNames={"studentId","tuteId"}))
public class StudentPurchase {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  public Long studentId, tuteId, orderId;
  public LocalDateTime purchasedAt = LocalDateTime.now();
}
