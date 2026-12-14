package com.salesagent.service;

import com.salesagent.entity.Opportunity;

import java.util.List;

public interface CsvDataService {
    List<Opportunity> loadOpportunities();
}
