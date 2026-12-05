package gym3.controller;

import gym3.exception.ValidationException;
import gym3.model.IncomeSummary;
import gym3.service.*;
import javafx.fxml.*;
import javafx.scene.chart.*;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.*;

public class DashboardController implements Initializable {

    @FXML
    private Label DC;
    @FXML
    private Label DM;
    @FXML
    private Label DT;
    @FXML
    private AreaChart<String, Number> dashboardChart;

    private final CoachService coachService;
    private final MemberService memberService;

    public DashboardController(CoachService coachService, MemberService memberService) {
        if (coachService == null || memberService == null) {
            throw new ValidationException("DashboardController dependencies cannot be null");
        }
        this.coachService = coachService;
        this.memberService = memberService;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        dashboardChart.setAnimated(false);
        refresh();
    }

    public void refresh() {
        DC.setText(String.valueOf(coachService.countActiveCoaches()));
        DM.setText(String.valueOf(memberService.countPaidMembers()));
        DT.setText(String.format(Locale.US, "$%.2f", memberService.sumPaidRevenue()));

        dashboardChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (IncomeSummary summary : memberService.getIncomeByStartDate(10)) {
            series.getData().add(new XYChart.Data<>(summary.date(), summary.total()));
        }
        dashboardChart.getData().add(series);
    }
}
