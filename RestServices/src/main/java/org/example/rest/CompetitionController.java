package org.example.rest;

import domain.Competition;
import org.apache.coyote.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import repository.IRepositoryCompetition;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/competitions")

public class CompetitionController {


    private final IRepositoryCompetition repositoryCompetition;
    private static Logger logger = LogManager.getLogger(CompetitionController.class);

    public  CompetitionController(IRepositoryCompetition repositoryCompetition) {
        this.repositoryCompetition = repositoryCompetition;
    }

    @GetMapping
    public List<Competition> getCompetitions() {
        logger.info("getCompetitions called in controller");
        return repositoryCompetition.findAll();
    }

    @PostMapping
    public Competition addCompetition(@RequestBody Competition competition) {
        logger.info("addCompetition called in controller");
        return repositoryCompetition.save(competition);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Competition> getCompetitionById(@PathVariable long id) {
        logger.info("getCompetitionById called in controller");
       Competition competition = repositoryCompetition.findOne(id);
       if (competition == null) {
           return ResponseEntity.notFound().build();
       }
       return ResponseEntity.ok(competition);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Competition> updateCompetition(@PathVariable long id, @RequestBody Competition competition) {
        logger.info("updateCompetition called in controller");
        competition.setId(id);
        Competition updatedCompetition = repositoryCompetition.update(competition);
        if (updatedCompetition == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedCompetition);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Competition> deleteCompetition(@PathVariable long id) {
        logger.info("deleteCompetition called in controller");
        Competition competition = repositoryCompetition.findOne(id);
        if (competition == null) {
            return ResponseEntity.notFound().build();
        }
        repositoryCompetition.delete(id);
        return ResponseEntity.ok(competition);
    }


    @GetMapping(params = "length")
    public List<Competition> getCompetitionsByLength(@RequestParam int length) {
        logger.info("getCompetitionsByLength called in controller with length: {}", length);
        return repositoryCompetition.findByLength(length);
    }


}
