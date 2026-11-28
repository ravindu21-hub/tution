package lk.rl.tutes;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="order_items")
public class OrderItem {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  public Long orderId, tuteId; public String title;
  @Column(precision=10,scale=2) public BigDecimal price;
}
