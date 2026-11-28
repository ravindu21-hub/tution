package lk.rl.tutes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;
/** Local-disk store. Swap body for your cloud storage SDK (S3/GCS) - keep the 3 methods. */
@Component
public class FileStore {
  private final Path root;
  FileStore(@Value("${storage.dir}") String dir) throws IOException { root = Path.of(dir); Files.createDirectories(root); }
  String save(MultipartFile f) throws IOException {
    if (f.getContentType()==null || !f.getContentType().equals("application/pdf")) throw new IllegalArgumentException("PDF only");
    String name = UUID.randomUUID()+".pdf"; Files.copy(f.getInputStream(), root.resolve(name)); return name;
  }
  Path load(String name){ return root.resolve(name); }
  void delete(String name){ try{ Files.deleteIfExists(root.resolve(name)); }catch(IOException ignored){} }
}
