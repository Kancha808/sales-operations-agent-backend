package com.salesagent.controller;

import com.salesagent.entity.Opportunity;
import com.salesagent.service.CsvDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CsvTestController {

    @Autowired
    private CsvDataService csvDataService;

    @GetMapping("/sales")
    public List<Opportunity> getAllSales() {
        return csvDataService.loadOpportunities();
    }

    @GetMapping("/sales/count")
    public int getSalesCount() {
        return csvDataService.loadOpportunities().size();
    }
}
