package lk.rl.tutes;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="tutes")
public class Tute {
  public enum Type { TUTE, WORKSHEET, MODEL_PAPER, PAST_PAPER, ANSWERS, MARKING_SCHEME }
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  public String title; @Column(length=2000) public String description;
  public String grade, subject, topic;
  @Enumerated(EnumType.STRING) public Type type = Type.TUTE;
  public LocalDate publicationDate;
  public boolean published = false;
  public boolean free = true;
  @Column(precision=10,scale=2) public BigDecimal price = BigDecimal.ZERO;
  @com.fasterxml.jackson.annotation.JsonIgnore public String filePath; // never exposed to students
}
