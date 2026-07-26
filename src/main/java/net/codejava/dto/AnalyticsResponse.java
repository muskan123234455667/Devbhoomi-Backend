package net.codejava.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnalyticsResponse {

    private Long placed;
    private Long shipped;
    private Long delivered;

    private Long currentMonthOrders;
    private Long previousMonthOrders;

    private Long currentMonthEarnings;
    private Long previousMonthEarnings;

    /** e.g. [{orderStatus: "Placed", count: 5}, ...] */
    private List<Map<String, Object>> orderStatusList;
}
