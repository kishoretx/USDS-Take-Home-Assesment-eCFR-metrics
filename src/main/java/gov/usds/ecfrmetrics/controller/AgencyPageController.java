package gov.usds.ecfrmetrics.controller;

import gov.usds.ecfrmetrics.dto.AgencyDetailViewDto;
import gov.usds.ecfrmetrics.service.AgencyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class AgencyPageController {

    private final AgencyService agencyService;

    public AgencyPageController(AgencyService agencyService) {
        this.agencyService = agencyService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("agencies", agencyService.getAgencySummaries());
        return "agencies"; // agencies.html
    }

    @GetMapping("/agencies/{id}")
    public String agencyDetail(@PathVariable Long id, Model model) {
        AgencyDetailViewDto dto = agencyService.getAgencyDetail(id);
        model.addAttribute("detail", dto);
        return "agency-detail"; // agency-detail.html
    }
}
