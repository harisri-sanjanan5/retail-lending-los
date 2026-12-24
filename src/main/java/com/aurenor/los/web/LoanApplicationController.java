package com.aurenor.los.web;

import com.aurenor.los.model.AmortizationLine;
import com.aurenor.los.model.LoanApplication;
import com.aurenor.los.service.LoanApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans/applications")
public class LoanApplicationController {

    @Autowired
    private LoanApplicationService loanApplicationService;

    @RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<LoanApplication> submit(@RequestBody LoanApplication application) {
        return new ResponseEntity<LoanApplication>(loanApplicationService.submit(application), HttpStatus.CREATED);
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public LoanApplication get(@PathVariable("id") Long id) {
        return loanApplicationService.get(id);
    }

    @RequestMapping(method = RequestMethod.GET)
    public List<LoanApplication> search(@RequestParam("name") String name) {
        return loanApplicationService.search(name);
    }

    @RequestMapping(value = "/{id}/decision", method = RequestMethod.POST)
    public LoanApplication decide(@PathVariable("id") Long id) {
        return loanApplicationService.decide(id);
    }

    @RequestMapping(value = "/{id}/schedule", method = RequestMethod.GET)
    public List<AmortizationLine> schedule(@PathVariable("id") Long id) {
        return loanApplicationService.schedule(id);
    }

    @RequestMapping(value = "/{id}/adverse-action-notice", method = RequestMethod.GET, produces = MediaType.TEXT_PLAIN_VALUE)
    public String notice(@PathVariable("id") Long id) {
        return loanApplicationService.adverseActionNotice(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflict(IllegalStateException e) {
        return error(HttpStatus.CONFLICT, e.getMessage());
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        Map<String, String> body = new HashMap<String, String>();
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return new ResponseEntity<Map<String, String>>(body, status);
    }
}
