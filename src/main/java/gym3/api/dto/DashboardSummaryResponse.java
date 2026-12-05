package gym3.api.dto;

import gym3.model.IncomeSummary;

import java.util.List;

public record DashboardSummaryResponse(
        int paidMembers,
        int activeCoaches,
        double totalRevenue,
        List<IncomeSummary> incomeHistory) {
}
