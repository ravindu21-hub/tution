package lk.rl.tutes;
import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
/** Authentication#getName() is assumed to be the student's numeric user id (set in your JWT filter). */
@RestController @RequestMapping("/api/tutes")
public class StudentTuteController {
  private final TuteRepo repo; private final PurchaseRepo purchases; private final FileStore store;
  StudentTuteController(TuteRepo r, PurchaseRepo p, FileStore s){ repo=r; purchases=p; store=s; }

  @GetMapping public List<Tute> browse(@RequestParam(required=false) String grade, @RequestParam(required=false) String q){
    return repo.browse(grade, q==null||q.isBlank()?null:q);
  }
  @GetMapping("/{id}") public Tute one(@PathVariable Long id){
    Tute t = repo.findById(id).filter(x->x.published).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    return t;
  }
  @GetMapping("/my-purchases") public List<Tute> mine(Authentication a){
    return purchases.findByStudentId(Long.valueOf(a.getName())).stream()
        .map(p -> repo.findById(p.tuteId).orElse(null)).filter(java.util.Objects::nonNull).toList();
  }
  /** Preview (inline) and download (attachment). Paid files require a VERIFIED purchase record. */
  @GetMapping("/{id}/file")
  public ResponseEntity<Resource> file(@PathVariable Long id, @RequestParam(defaultValue="false") boolean download, Authentication a){
    Tute t = repo.findById(id).filter(x->x.published).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if(!t.free){
      boolean owns = purchases.existsByStudentIdAndTuteId(Long.valueOf(a.getName()), id);
      if(!owns) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Purchase required");
    }
    Resource r = new FileSystemResource(store.load(t.filePath));
    return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
      .header(HttpHeaders.CONTENT_DISPOSITION, (download?"attachment":"inline")+"; filename=\""+t.title.replaceAll("[^\\w .-]","")+".pdf\"").body(r);
  }
}
