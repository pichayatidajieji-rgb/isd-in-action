package tacos.web.api;

import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.web.bind.annotation.DeleteMapping;

import tacos.Taco;
import tacos.data.TacoRepository;


@RestController
@RequestMapping(path="/api/tacos",                      // <1>
                produces="application/json")
@CrossOrigin(origins="http://tacocloud:8080")        // <2>
public class TacoController {
  private TacoRepository tacoRepo;

  public TacoController(TacoRepository tacoRepo) {
    this.tacoRepo = tacoRepo;
  }

  @GetMapping(params="recent")
  public Iterable<Taco> recentTacos() {                 //<3>
    PageRequest page = PageRequest.of(
            0, 12, Sort.by("createdAt").descending());
    return tacoRepo.findAll(page).getContent();
  }

  @PostMapping(consumes="application/json")
  @ResponseStatus(HttpStatus.CREATED)
  public Taco postTaco(@RequestBody Taco taco) {
    return tacoRepo.save(taco);
  }
  // tacocloud-api/src/main/java/tacos/web/api/TacoController.java
  @PostMapping(path="/mytaco", consumes="application/json")
  @ResponseStatus(HttpStatus.CREATED)
  public Taco postMyTaco(@RequestBody Taco taco) {
    return tacoRepo.save(taco);
  }
  /*
   Test POST /api/tacos/mytaco (Windows PowerShell):
   '{"name":"My Taco","ingredients":[{"id":"FLTO","name":"Flour Tortilla","type":"WRAP"},{"id":"CHED","name":"Cheddar","type":"CHEESE"}]}' | Out-File -Encoding ascii mytaco.json
   curl.exe -i -X POST http://localhost:8080/api/tacos/mytaco -H "Content-Type: application/json" -H "Accept: application/json" --data-binary "@mytaco.json"
   Remove-Item .\mytaco.json
   */

  @GetMapping("/{id}")
  public Optional<Taco> tacoById(@PathVariable("id") Long id) {
    return tacoRepo.findById(id);
  }

@DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteTaco(@PathVariable("id") Long id) {
    try {
      tacoRepo.deleteById(id);
    } catch (EmptyResultDataAccessException e) {}
  }

  /*
  @GetMapping("/{id}")
  public ResponseEntity<Taco> tacoById(@PathVariable("id") Long id) {
    Optional<Taco> optTaco = tacoRepo.findById(id);
    if (optTaco.isPresent()) {
      return new ResponseEntity<>(optTaco.get(), HttpStatus.OK);
    }
    return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
  }
  */

}
