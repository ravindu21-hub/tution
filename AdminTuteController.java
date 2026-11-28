package lk.rl.tutes;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@RestController @RequestMapping("/api/admin/tutes") @PreAuthorize("hasRole('ADMIN')")
public class AdminTuteController {
  private final TuteRepo repo; private final FileStore store;
  AdminTuteController(TuteRepo r, FileStore s){ repo=r; store=s; }

  @GetMapping public List<Tute> all(){ return repo.findAll(); }

  @PostMapping(consumes="multipart/form-data")
  public Tute create(@RequestParam MultipartFile file, @RequestParam String title, @RequestParam(required=false) String description,
      @RequestParam String grade, @RequestParam String subject, @RequestParam(required=false) String topic,
      @RequestParam(defaultValue="TUTE") Tute.Type type, @RequestParam(required=false) LocalDate publicationDate,
      @RequestParam(defaultValue="true") boolean free, @RequestParam(defaultValue="0") BigDecimal price) throws IOException {
    Tute t = new Tute();
    apply(t,title,description,grade,subject,topic,type,publicationDate,free,price);
    t.filePath = store.save(file);
    return repo.save(t);
  }

  @PutMapping("/{id}")
  public Tute update(@PathVariable Long id, @RequestParam String title, @RequestParam(required=false) String description,
      @RequestParam String grade, @RequestParam String subject, @RequestParam(required=false) String topic,
      @RequestParam Tute.Type type, @RequestParam(required=false) LocalDate publicationDate,
      @RequestParam boolean free, @RequestParam(defaultValue="0") BigDecimal price) {
    Tute t = repo.findById(id).orElseThrow();
    apply(t,title,description,grade,subject,topic,type,publicationDate,free,price);
    return repo.save(t);
  }

  @PutMapping(value="/{id}/file", consumes="multipart/form-data")
  public Tute replaceFile(@PathVariable Long id, @RequestParam MultipartFile file) throws IOException {
    Tute t = repo.findById(id).orElseThrow(); String old = t.filePath;
    t.filePath = store.save(file); repo.save(t); store.delete(old); return t;
  }

  @PatchMapping("/{id}/publish")
  public Tute publish(@PathVariable Long id, @RequestParam boolean published){
    Tute t = repo.findById(id).orElseThrow(); t.published = published; return repo.save(t);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id){
    repo.findById(id).ifPresent(t -> { store.delete(t.filePath); repo.delete(t); });
    return ResponseEntity.noContent().build();
  }

  private void apply(Tute t,String title,String d,String g,String s,String tp,Tute.Type ty,LocalDate pd,boolean free,BigDecimal price){
    if(!free && price.signum()<=0) throw new IllegalArgumentException("Paid tutes need a price > 0");
    t.title=title; t.description=d; t.grade=g; t.subject=s; t.topic=tp; t.type=ty;
    t.publicationDate = pd!=null?pd:LocalDate.now(); t.free=free; t.price=free?BigDecimal.ZERO:price;
  }
}
