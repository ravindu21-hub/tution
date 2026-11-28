package lk.rl.tutes;
import org.springframework.data.jpa.repository.*;
import java.time.LocalDateTime;
import java.util.*;
interface TuteRepo extends JpaRepository<Tute,Long> {
  @Query("select t from Tute t where t.published=true and (:grade is null or t.grade=:grade) and (:q is null or lower(t.topic) like lower(concat('%',:q,'%')) or lower(t.title) like lower(concat('%',:q,'%')))")
  List<Tute> browse(String grade, String q);
}
interface OrderRepo extends JpaRepository<Orders,Long> { List<Orders> findByStudentIdOrderByIdDesc(Long s); }
interface OrderItemRepo extends JpaRepository<OrderItem,Long> { List<OrderItem> findByOrderId(Long o); }
interface PurchaseRepo extends JpaRepository<StudentPurchase,Long> {
  boolean existsByStudentIdAndTuteId(Long s, Long t); List<StudentPurchase> findByStudentId(Long s);
}
interface TxRepo extends JpaRepository<PaymentTransaction,Long> {
  boolean existsByGatewayPaymentId(String id);
  List<PaymentTransaction> findByPaidAtBetweenOrderByPaidAtDesc(LocalDateTime a, LocalDateTime b);
  List<PaymentTransaction> findByStudentIdOrderByPaidAtDesc(Long s);
}
