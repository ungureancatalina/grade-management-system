package ro.tpjad.reports.service;

import org.springframework.stereotype.Service;
import ro.tpjad.reports.client.GradesClient;
import ro.tpjad.reports.dto.GradeDistribution;
import ro.tpjad.reports.dto.GradeView;
import ro.tpjad.reports.dto.OverallReport;
import ro.tpjad.reports.dto.RankingEntry;
import ro.tpjad.reports.dto.StudentAverage;
import ro.tpjad.reports.dto.SubjectStatistics;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// Computes reports from the marks returned by grades-service
@Service
public class ReportService {

    private static final Comparator<StudentResult> RANKING = Comparator
            .comparing(StudentResult::totals, Totals::compareWeightedAverage)
            .reversed()
            .thenComparing(StudentResult::studentId);

    private final GradesClient gradesClient;

    public ReportService(GradesClient gradesClient) {
        this.gradesClient = gradesClient;
    }

    // One list gives both the averages and the number of people ahead of this student
    public StudentAverage studentAverage(Long studentId) {
        List<StudentResult> students = groupByStudent(gradesClient.findAllGrades());
        Totals totals = students.stream()
                .filter(student -> student.studentId().equals(studentId))
                .map(StudentResult::totals)
                .findFirst()
                // Only an absent id needs a second call to distinguish no grades from no student
                .orElseGet(() -> new Totals(gradesClient.findGradesOfStudent(studentId)));

        Integer position = null;
        if (totals.credits > 0) {
            position = 1 + (int) students.stream()
                    .filter(student -> student.totals().compareWeightedAverage(totals) > 0)
                    .count();
        }
        return new StudentAverage(studentId, totals.average(), totals.weightedAverage(), position,
                totals.count, totals.passing, totals.earnedCredits, totals.credits, totals.passRate());
    }

    // Equal weighted averages share a position, so a tie for first leaves the next at third
    public List<RankingEntry> ranking() {
        List<StudentResult> students = groupByStudent(gradesClient.findAllGrades()).stream()
                .filter(student -> student.totals().credits > 0)
                .sorted(RANKING)
                .toList();

        List<RankingEntry> entries = new ArrayList<>();
        int position = 0;
        for (int i = 0; i < students.size(); i++) {
            StudentResult student = students.get(i);
            if (i == 0 || student.totals().compareWeightedAverage(students.get(i - 1).totals()) != 0) {
                position = i + 1;
            }
            entries.add(student.entry(position));
        }
        return entries;
    }

    // The global averages and pass rate use all marks, without averaging the averages
    public OverallReport overview() {
        List<GradeView> grades = gradesClient.findAllGrades();
        Totals totals = new Totals(grades);
        List<StudentResult> students = groupByStudent(grades);
        RankingEntry top = students.stream()
                .filter(student -> student.totals().credits > 0)
                .min(RANKING)
                .map(student -> student.entry(1))
                .orElse(null);
        long subjects = grades.stream().map(GradeView::subjectId).distinct().count();

        return new OverallReport(students.size(), totals.count, subjects, totals.average(),
                totals.weightedAverage(), totals.passRate(), top);
    }

    // An ungraded subject has no minimum, maximum, average or pass rate
    public SubjectStatistics subjectStatistics(Long subjectId) {
        List<GradeView> grades = gradesClient.findGradesOfSubject(subjectId);
        Totals totals = new Totals(grades);
        Integer highest = grades.stream().map(GradeView::value).max(Integer::compareTo).orElse(null);
        Integer lowest = grades.stream().map(GradeView::value).min(Integer::compareTo).orElse(null);
        return new SubjectStatistics(subjectId, totals.count, totals.average(), highest, lowest, totals.passRate());
    }

    // Include every mark on the scale, even those nobody received
    public List<GradeDistribution> distribution(Long subjectId) {
        int[] counts = new int[11];
        for (GradeView grade : gradesClient.findGradesOfSubject(subjectId)) {
            counts[grade.value()]++;
        }
        return IntStream.rangeClosed(1, 10)
                .mapToObj(value -> new GradeDistribution(value, counts[value]))
                .toList();
    }

    // Group by identifier because two students may have the same name
    private List<StudentResult> groupByStudent(List<GradeView> grades) {
        return grades.stream().collect(Collectors.groupingBy(GradeView::studentId))
                .entrySet().stream()
                .map(entry -> new StudentResult(entry.getKey(), entry.getValue().getFirst().studentName(),
                        new Totals(entry.getValue())))
                .toList();
    }

    private record StudentResult(Long studentId, String name, Totals totals) {
        private RankingEntry entry(int position) {
            return new RankingEntry(position, studentId, name, totals.count,
                    totals.average(), totals.weightedAverage(), totals.earnedCredits);
        }
    }

    // Keep integer sums until the response is built
    private static class Totals {
        private final int count;
        private int passing;
        private long sum;
        private long weightedSum;
        private long credits;
        private long earnedCredits;

        private Totals(List<GradeView> grades) {
            count = grades.size();
            for (GradeView grade : grades) {
                sum += grade.value();
                weightedSum += (long) grade.value() * grade.credits();
                credits += grade.credits();
                if (grade.passing()) {
                    passing++;
                    earnedCredits += grade.credits();
                }
            }
        }

        // Compare the fractions before rounding, so 9.061 and 9.064 do not tie
        private int compareWeightedAverage(Totals other) {
            return Long.compare(weightedSum * other.credits, other.weightedSum * credits);
        }

        private BigDecimal average() {
            return divide(sum, count);
        }

        private BigDecimal weightedAverage() {
            return divide(weightedSum, credits);
        }

        private BigDecimal passRate() {
            return divide(100L * passing, count);
        }

        private BigDecimal divide(long numerator, long denominator) {
            return denominator == 0 ? null : BigDecimal.valueOf(numerator)
                    .divide(BigDecimal.valueOf(denominator), 2, RoundingMode.HALF_UP);
        }
    }
}
