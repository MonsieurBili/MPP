package org.example.rest;

import domain.Competition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.slf4j.LoggerFactory;
import util.Style;

public class StartRestClient {
    private static final org.slf4j.Logger log = LoggerFactory.getLogger(StartRestClient.class);

    public static void main(String[] args) {
        RestClientCompetition client = new RestClientCompetition();
        Logger logger = LogManager.getLogger(CompetitionController.class);


        try {
            logger.info("Create Competition");
            Competition newComp = new Competition();
            newComp.setLength(100);
            newComp.setStyle(Style.Freestyle);
            Competition savedComp = client.create(newComp);
            logger.info("Saved with ID: " + savedComp.getId());

            logger.info("Find By Id");
            Competition found = client.getById(1);
            logger.info("Found with length: " + found.getLength());

            logger.info("Update Competition");
            found.setLength(200);
            Competition updated = client.update(found);
            System.out.println("Updated with " + updated.getLength());

            log.info("Find all Competitions");
            Competition[] all = client.getAll();
            log.info("Total competitions: " + all.length);

            log.info("Delete Competition");
            client.delete(5);
            System.out.println("Competition deleted");

        } catch (Exception e) {
            System.err.println("Test failed" + e.getMessage());
        }
    }
}
