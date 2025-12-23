package com.example.demo.controller;

import com.example.demo.entity.Driver;
import com.example.demo.entity.Ticket;
import com.example.demo.service.DriverService;
import com.example.demo.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
public class WebController {

    @Autowired
    private DriverService driverService;
    
    @Autowired
    private TicketRepository ticketRepository;

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        List<Driver> allDrivers = driverService.searchDrivers("", "", "");
        List<Ticket> allTickets = ticketRepository.findAll();

        // 1. Tính tổng doanh thu
        double totalRevenue = allTickets.stream().mapToDouble(Ticket::getPrice).sum();
        
        // 2. Đếm số vé đã bán
        int totalTickets = allTickets.size();
        
        // 3. Tài xế đang hoạt động (Đang chạy)
        long activeDrivers = allDrivers.stream().filter(d -> "Đang chạy".equals(d.getStatus())).count();
        
        // 4. Tuyến đang hoạt động (Unique các chuyến xe)
        long activeRoutes = allTickets.stream().map(t -> t.getStartLocation() + "-" + t.getEndLocation()).distinct().count();

        model.addAttribute("revenue", String.format("%,.0f", totalRevenue) + "đ");
        model.addAttribute("ticketCount", totalTickets);
        model.addAttribute("activeDrivers", activeDrivers);
        model.addAttribute("totalDrivers", allDrivers.size());
        model.addAttribute("activeRoutes", activeRoutes);
        model.addAttribute("drivers", allDrivers);
        model.addAttribute("tickets", allTickets);

        return "dashboard";
    }

    // --- CÁC HÀM QUẢN LÝ DRIVER GIỮ NGUYÊN ---
    @GetMapping("/home")
    public String viewHomePage(@RequestParam(value = "searchName", required = false) String name,
                               @RequestParam(value = "searchPhone", required = false) String phone,
                               @RequestParam(value = "searchTrip", required = false) String trip, Model model) {
        List<Driver> listDrivers = driverService.searchDrivers(name, phone, trip);
        int nextId = 1;
        if (!listDrivers.isEmpty()) {
            try {
                nextId = listDrivers.stream().mapToInt(d -> Integer.parseInt(d.getDriverId())).max().orElse(0) + 1;
            } catch (Exception e) { nextId = listDrivers.size() + 1; }
        }
        model.addAttribute("drivers", listDrivers);
        model.addAttribute("nextId", nextId);
        return "index";
    }

    @PostMapping("/save")
    public String saveDriver(@ModelAttribute("driver") Driver driver) {
        driverService.saveDriver(driver);
        return "redirect:/home";
    }

    @GetMapping("/delete/{id}")
    public String deleteDriver(@PathVariable String id) {
        driverService.deleteDriver(id);
        return "redirect:/home";
    }

    // --- QUẢN LÝ VÉ ---
    @GetMapping("/tickets/new")
    public String showCreateTicketForm(Model model) {
        model.addAttribute("ticket", new Ticket());
        List<Driver> availableDrivers = driverService.searchDrivers("", "", "")
                .stream().filter(d -> "Sẵn sàng".equals(d.getStatus())).toList();
        model.addAttribute("drivers", availableDrivers);
        return "create_ticket";
    }

    @PostMapping("/tickets/save")
    public String saveTicket(@ModelAttribute("ticket") Ticket ticket) {
        ticketRepository.save(ticket);
        String tripInfo = ticket.getStartLocation() + " - " + ticket.getEndLocation();
        if (ticket.getDriver() != null) {
            driverService.updateDriverStatusFromTicket(ticket.getDriver().getDriverId(), tripInfo);
        }
        return "redirect:/dashboard"; // Sau khi tạo vé xong chuyển về Dashboard xem kết quả
    }
}