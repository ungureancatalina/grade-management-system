package ro.tpjad.reports.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.ResourceAccessException;
import ro.tpjad.reports.client.GradesClient;
import ro.tpjad.reports.dto.GradeDistribution;
import ro.tpjad.reports.dto.GradeView;
import ro.tpjad.reports.dto.OverallReport;
import ro.tpjad.reports.dto.RankingEntry;
import ro.tpjad.reports.dto.StudentAverage;
import ro.tpjad.reports.dto.SubjectStatistics;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

// Unit tests using the marks and credits from V2__seed_demo_data.sql
@ExtendWith(MockitoExtension.class)
@DisplayName("ReportService")
class ReportServiceTest {

    private static final List<GradeView> DEMO = List.of(
            grade(1, "Catalina Ungurean", 1, 6, 10),
            grade(1, "Catalina Ungurean", 2, 5, 9),
            grade(1, "Catalina Ungurean", 3, 5, 8),
            grade(2, "Andrei Popescu", 1, 6, 8),
            grade(2, "Andrei Popescu", 2, 5, 7),
            grade(3, "Maria Ionescu", 1, 6, 9),
            grade(3, "Maria Ionescu", 4, 6, 10),
            grade(4, "Radu Dumitru", 4, 6, 6),
            grade(4, "Radu Dumitru", 5, 5, 4),
            grade(5, "Elena Marin", 5, 5, 9));

    @Mock
    private GradesClient gradesClient;

    @InjectMocks
    private ReportService reportService;

    @Test
    @DisplayName("computes Catalina's averages, credits and position from one response")
    void studentAverage() {
        when(gradesClient.findAllGrades()).thenReturn(DEMO);

        StudentAverage student = reportService.studentAverage(1L);

        assertThat(student.simpleAverage()).isEqualByComparingTo("9.00");
        assertThat(student.weightedAverage()).isEqualByComparingTo("9.06");
        assertThat(student.position()).isEqualTo(2);
        assertThat(student.totalCredits()).isEqualTo(16);
        assertThat(student.earnedCredits()).isEqualTo(16);
        assertThat(student.gradeCount()).isEqualTo(3);
        assertThat(student.passingCount()).isEqualTo(3);
        assertThat(student.passRate()).isEqualByComparingTo("100.00");
        verify(gradesClient).findAllGrades();
        verifyNoMoreInteractions(gradesClient);
    }

    @Test
    @DisplayName("a failed mark affects the average but earns no credits")
    void failedMarkCounts() {
        when(gradesClient.findAllGrades()).thenReturn(DEMO);

        StudentAverage student = reportService.studentAverage(4L);

        assertThat(student.weightedAverage()).isEqualByComparingTo("5.09");
        assertThat(student.passRate()).isEqualByComparingTo("50.00");
        assertThat(student.earnedCredits()).isEqualTo(6);
        assertThat(student.totalCredits()).isEqualTo(11);
    }

    @Test
    @DisplayName("orders the five seeded students by weighted average")
    void weightedRanking() {
        when(gradesClient.findAllGrades()).thenReturn(DEMO);

        List<RankingEntry> ranking = reportService.ranking();

        assertThat(ranking).extracting(RankingEntry::studentName).containsExactly(
                "Maria Ionescu", "Catalina Ungurean", "Elena Marin", "Andrei Popescu", "Radu Dumitru");
        assertThat(ranking).extracting(entry -> entry.weightedAverage().toPlainString())
                .containsExactly("9.50", "9.06", "9.00", "7.55", "5.09");
        assertThat(ranking).extracting(RankingEntry::position).containsExactly(1, 2, 3, 4, 5);
        verify(gradesClient).findAllGrades();
        verifyNoMoreInteractions(gradesClient);
    }

    @Test
    @DisplayName("equal averages share a rank, ordered by student id even with identical names")
    void tiedRanking() {
        when(gradesClient.findAllGrades()).thenReturn(List.of(
                grade(3, "Alex", 1, 5, 9),
                grade(2, "Alex", 1, 6, 8),
                grade(1, "Sam", 1, 4, 8),
                grade(1, "Sam", 2, 4, 10)));

        List<RankingEntry> ranking = reportService.ranking();

        assertThat(ranking).extracting(RankingEntry::studentId).containsExactly(1L, 3L, 2L);
        assertThat(ranking).extracting(RankingEntry::position).containsExactly(1, 1, 3);
        assertThat(reportService.studentAverage(3L).position()).isEqualTo(1);
        assertThat(reportService.studentAverage(2L).position()).isEqualTo(3);
        assertThat(reportService.overview().topStudent().studentId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("9.0625 ranks ahead of 9 + 1/17 even though both display as 9.06")
    void ranksBeforeRounding() {
        when(gradesClient.findAllGrades()).thenReturn(List.of(
                grade(1, "Alex", 1, 16, 9), grade(1, "Alex", 2, 1, 10),
                grade(2, "Sam", 1, 15, 9), grade(2, "Sam", 2, 1, 10)));

        List<RankingEntry> ranking = reportService.ranking();

        assertThat(ranking).extracting(RankingEntry::studentId).containsExactly(2L, 1L);
        assertThat(ranking).extracting(RankingEntry::position).containsExactly(1, 2);
        assertThat(ranking).allSatisfy(entry ->
                assertThat(entry.weightedAverage()).isEqualByComparingTo("9.06"));
    }

    @Test
    @DisplayName("rounds a half cent upwards only in the final result")
    void roundsHalfUp() {
        when(gradesClient.findAllGrades()).thenReturn(List.of(
                grade(1, "Alex", 1, 7, 9), grade(1, "Alex", 2, 1, 10)));

        assertThat(reportService.studentAverage(1L).weightedAverage()).isEqualByComparingTo("9.13");
    }

    @Test
    @DisplayName("calculates statistics for Mobile and Cloud Applications")
    void subjectStatistics() {
        when(gradesClient.findGradesOfSubject(5L)).thenReturn(DEMO.subList(8, 10));

        SubjectStatistics statistics = reportService.subjectStatistics(5L);

        assertThat(statistics.subjectId()).isEqualTo(5L);
        assertThat(statistics.gradeCount()).isEqualTo(2);
        assertThat(statistics.average()).isEqualByComparingTo("6.50");
        assertThat(statistics.highest()).isEqualTo(9);
        assertThat(statistics.lowest()).isEqualTo(4);
        assertThat(statistics.passRate()).isEqualByComparingTo("50.00");
    }

    @Test
    @DisplayName("uses the passing flag supplied by grades-service")
    void usesPassingFlag() {
        GradeView failed = new GradeView(1L, 1L, "Alex", 1L, "Test", "T", 5, 8, null, null, false);
        when(gradesClient.findAllGrades()).thenReturn(List.of(failed));
        when(gradesClient.findGradesOfSubject(1L)).thenReturn(List.of(failed));

        assertThat(reportService.studentAverage(1L).earnedCredits()).isZero();
        assertThat(reportService.overview().passRate()).isZero();
        assertThat(reportService.subjectStatistics(1L).passRate()).isZero();
    }

    @Test
    @DisplayName("returns all ten bars including zeros for Mobile and Cloud Applications")
    void distribution() {
        when(gradesClient.findGradesOfSubject(5L)).thenReturn(DEMO.subList(8, 10));

        List<GradeDistribution> bars = reportService.distribution(5L);

        assertThat(bars).extracting(GradeDistribution::value).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        assertThat(bars).extracting(GradeDistribution::count).containsExactly(0, 0, 0, 1, 0, 0, 0, 0, 1, 0);
    }

    @Test
    @DisplayName("counts repeated grades and both ends of the scale")
    void distributionCountsRepeats() {
        when(gradesClient.findGradesOfSubject(1L)).thenReturn(List.of(
                grade(1, "Alex", 1, 6, 1), grade(2, "Sam", 1, 6, 10), grade(3, "Ben", 1, 6, 10)));

        assertThat(reportService.distribution(1L)).extracting(GradeDistribution::count)
                .containsExactly(1, 0, 0, 0, 0, 0, 0, 0, 0, 2);
    }

    @Test
    @DisplayName("counts people and subjects once and computes averages across all ten grades")
    void overview() {
        when(gradesClient.findAllGrades()).thenReturn(DEMO);

        OverallReport report = reportService.overview();

        assertThat(report.gradedStudents()).isEqualTo(5);
        assertThat(report.totalGrades()).isEqualTo(10);
        assertThat(report.subjectsCovered()).isEqualTo(5);
        assertThat(report.simpleAverage()).isEqualByComparingTo("8.00");
        assertThat(report.weightedAverage()).isEqualByComparingTo("8.05");
        assertThat(report.passRate()).isEqualByComparingTo("90.00");
        assertThat(report.topStudent().studentName()).isEqualTo("Maria Ionescu");
        assertThat(report.topStudent().weightedAverage()).isEqualByComparingTo("9.50");
        verify(gradesClient).findAllGrades();
        verifyNoMoreInteractions(gradesClient);
    }

    @Test
    @DisplayName("an empty dataset has counts of zero, no averages and no ranking")
    void emptyDataset() {
        when(gradesClient.findAllGrades()).thenReturn(List.of());

        assertThat(reportService.ranking()).isEmpty();
        assertThat(reportService.overview()).isEqualTo(new OverallReport(0, 0, 0, null, null, null, null));
    }

    @Test
    @DisplayName("a known student can have no marks and no rank")
    void studentWithoutGrades() {
        when(gradesClient.findAllGrades()).thenReturn(DEMO);
        when(gradesClient.findGradesOfStudent(6L)).thenReturn(List.of());

        assertThat(reportService.studentAverage(6L))
                .isEqualTo(new StudentAverage(6L, null, null, null, 0, 0, 0, 0, null));
        verify(gradesClient).findGradesOfStudent(6L);
    }

    @Test
    @DisplayName("a subject without marks still has ten zero counts")
    void subjectWithoutGrades() {
        when(gradesClient.findGradesOfSubject(6L)).thenReturn(List.of());

        assertThat(reportService.subjectStatistics(6L))
                .isEqualTo(new SubjectStatistics(6L, 0, null, null, null, null));
        assertThat(reportService.distribution(6L)).hasSize(10)
                .allSatisfy(bar -> assertThat(bar.count()).isZero());
    }

    @Test
    @DisplayName("without credits the simple average still exists but the weighted average does not")
    void zeroCredits() {
        when(gradesClient.findAllGrades()).thenReturn(List.of(grade(1, "Alex", 1, 0, 9)));

        StudentAverage student = reportService.studentAverage(1L);

        assertThat(student.simpleAverage()).isEqualByComparingTo("9.00");
        assertThat(student.weightedAverage()).isNull();
        assertThat(student.position()).isNull();
        assertThat(reportService.ranking()).isEmpty();
        assertThat(reportService.overview().weightedAverage()).isNull();
        assertThat(reportService.overview().topStudent()).isNull();
    }

    @Test
    @DisplayName("a connection failure is never reported as an empty ranking")
    void unavailableGradesService() {
        when(gradesClient.findAllGrades()).thenThrow(new ResourceAccessException("Connection refused"));

        assertThatThrownBy(reportService::ranking).isInstanceOf(ResourceAccessException.class);
    }

    private static GradeView grade(long studentId, String name, long subjectId, int credits, int value) {
        return new GradeView(null, studentId, name, subjectId, null, null, credits, value, null, null, value >= 5);
    }
}
