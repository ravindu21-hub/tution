package lk.rl.tutes;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="orders")
public class Orders {
  public enum Status { PENDING, PAID, FAILED, CANCELLED, CHARGEDBACK }
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  public Long studentId;
  @Column(precision=10,scale=2) public BigDecimal total;
  @Enumerated(EnumType.STRING) public Status status = Status.PENDING;
  public LocalDateTime createdAt = LocalDateTime.now();
}
