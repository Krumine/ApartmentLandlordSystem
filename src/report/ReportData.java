package report;

import java.util.List;

public record ReportData(List<String> columns, List<List<Object>> rows, String summary) {
    public ReportData {
        columns = List.copyOf(columns);
        rows = rows.stream().map(List::copyOf).toList();
    }
}
