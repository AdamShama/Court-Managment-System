package control;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import Exceptions.FutureDateException;
import Exceptions.NegativeNumberOfLossesAmountException;
import Exceptions.NegativeSalaryException;
import enums.Gender;
import enums.Position;
import enums.Specialization;
import enums.Status;
import model.Accused;
import model.Appeal;
import model.Case;
import model.Courtroom;
import model.CriminalCase;
import model.Department;
import model.Document;
import model.Employee;
import model.FamilyCase;
import model.FinancialCase;
import model.Judge;
import model.Lawyer;
import model.Meeting;
import model.Person;
import model.Testimony;
import model.Verdict;
import model.Witness;
import utils.DBConnection;

public class DatabaseLoader {

    private static final Court court = Court.getInstance();

    private static final Map<Integer, PersonRow> personRows = new HashMap<>();
    private static final Map<String, FinancialRow> financialRows = new HashMap<>();
    private static final Map<String, CriminalRow> criminalRows = new HashMap<>();
    private static final Map<String, FamilyRow> familyRows = new HashMap<>();

    public static void loadAllDataFromAccess() {
        personRows.clear();
        financialRows.clear();
        criminalRows.clear();
        familyRows.clear();

        loadPersons();
        loadSubtypeTables();

        loadEmployees();
        loadDepartments();
        loadJudges();
        loadLawyers();
        connectLawyersToDepartments();
        loadWitnesses();
        loadAccuseds();
        loadCourtrooms();
        loadEmployeeDepartments();
        loadCases();
        loadDocuments();
        loadMeetings();
        loadTestimonies();
        loadVerdicts();
        loadAppeals();

        System.out.println("Data loaded from Access successfully.");
    }

    private static void loadPersons() {
        String sql = "SELECT * FROM Person";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                PersonRow p = new PersonRow();
                p.personId = rs.getInt("PersonID");
                p.firstName = rs.getString("FirstName");
                p.lastName = rs.getString("LastName");
                p.birthDate = rs.getDate("BirthDate");
                p.address = rs.getString("Address");
                p.phoneNumber = rs.getString("PhoneNumber");
                p.email = rs.getString("Email");
                p.gender = Gender.valueOf(rs.getString("Gender"));
                personRows.put(p.personId, p);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadSubtypeTables() {
        loadFinancialRows();
        loadCriminalRows();
        loadFamilyRows();
    }

    private static void loadFinancialRows() {
        String sql = "SELECT * FROM FinancialCase";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                FinancialRow row = new FinancialRow();
                row.caseCode = rs.getString("CaseCode");
                row.lossesAmount = rs.getDouble("LossesAmount");
                row.damagedItem = rs.getString("DamagedItem");
                financialRows.put(row.caseCode, row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadCriminalRows() {
        String sql = "SELECT * FROM CriminalCase";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                CriminalRow row = new CriminalRow();
                row.caseCode = rs.getString("CaseCode");
                row.victimPersonId = rs.getInt("VictimPersonID");
                row.crimeScene = rs.getString("CrimeScene");
                row.crimeTool = rs.getString("CrimeTool");
                criminalRows.put(row.caseCode, row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadFamilyRows() {
        String sql = "SELECT * FROM FamilyCase";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                FamilyRow row = new FamilyRow();
                row.caseCode = rs.getString("CaseCode");
                row.victimPersonId = rs.getInt("VictimPersonID");
                row.relationType = rs.getString("RelationType");
                familyRows.put(row.caseCode, row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadEmployees() {
        String sql = "SELECT * FROM Employee";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("EmployeeID");
                PersonRow p = personRows.get(id);
                if (p == null) continue;

                Employee employee = new Employee(
                        id,
                        p.firstName,
                        p.lastName,
                        p.birthDate,
                        p.address,
                        p.phoneNumber,
                        p.email,
                        p.gender,
                        rs.getDate("WorkStartDate"),
                        rs.getDouble("Salary"),
                        Position.valueOf(rs.getString("Position"))
                );

                court.addEmployee(employee);
            }

        } catch (NegativeSalaryException | FutureDateException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadDepartments() {
        String sql = "SELECT * FROM Department";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Department department = new Department(
                        rs.getInt("DepartmentID"),
                        rs.getString("DepartmentName"),
                        court.getRealEmployee(rs.getInt("ManagerEmployeeID")),
                        rs.getString("Building"),
                        Specialization.valueOf(rs.getString("Specialization"))
                );

                court.addDepartment(department);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadJudges() {
        String sql =
                "SELECT J.JudgeID, J.ExperienceYear, L.Specialization, L.LicenseNumber, L.Salary " +
                "FROM Judge J INNER JOIN Lawyer L ON J.JudgeID = L.LawyerID";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("JudgeID");
                PersonRow p = personRows.get(id);
                if (p == null) continue;

                Judge judge = new Judge(
                        id,
                        p.firstName,
                        p.lastName,
                        p.birthDate,
                        p.address,
                        p.phoneNumber,
                        p.email,
                        p.gender,
                        Specialization.valueOf(rs.getString("Specialization")),
                        rs.getInt("LicenseNumber"),
                        rs.getDouble("Salary"),
                        rs.getInt("ExperienceYear")
                );

                court.addJudge(judge);
            }

        } catch (FutureDateException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadLawyers() {
        String sql = "SELECT * FROM Lawyer ORDER BY LawyerID";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("LawyerID");

                if (court.getRealJudge(id) != null) {
                    continue;
                }

                PersonRow p = personRows.get(id);
                if (p == null) continue;

                Lawyer lawyer = new Lawyer(
                        id,
                        p.firstName,
                        p.lastName,
                        p.birthDate,
                        p.address,
                        p.phoneNumber,
                        p.email,
                        p.gender,
                        Specialization.valueOf(rs.getString("Specialization")),
                        rs.getInt("LicenseNumber"),
                        rs.getDouble("Salary")
                );

                court.addLawyer(lawyer);
            }

        } catch (FutureDateException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void connectLawyersToDepartments() {
        String sql = "SELECT LawyerID, DepartmentID FROM Lawyer ORDER BY LawyerID";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int lawyerId = rs.getInt("LawyerID");
                int departmentId = rs.getInt("DepartmentID");

                Department department = court.getRealDepartment(departmentId);
                Lawyer lawyer = court.getRealLawyer(lawyerId);

                if (department != null && lawyer != null) {
                    if (lawyer instanceof Judge) {
                        court.addJudgeToDepartment(department, (Judge) lawyer);
                    } else {
                        court.addLawyerToDepartment(department, lawyer);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadWitnesses() {
        String sql = "SELECT * FROM Witness ORDER BY WitnessID";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("WitnessID");
                PersonRow p = personRows.get(id);
                if (p == null) continue;

                Witness witness = new Witness(
                        id,
                        p.firstName,
                        p.lastName,
                        p.birthDate,
                        p.address,
                        p.phoneNumber,
                        p.email,
                        p.gender
                );

                court.addWitness(witness);
            }

        } catch (FutureDateException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadAccuseds() {
        String sql = "SELECT * FROM Accused ORDER BY AccusedID";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("AccusedID");
                PersonRow p = personRows.get(id);
                if (p == null) continue;

                Accused accused = new Accused(
                        id,
                        p.firstName,
                        p.lastName,
                        p.birthDate,
                        p.address,
                        p.phoneNumber,
                        p.email,
                        p.gender,
                        rs.getString("JobTitle")
                );

                court.addAccused(accused);
            }

        } catch (FutureDateException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadCourtrooms() {
        String sql = "SELECT * FROM Courtroom ORDER BY CourtroomNumber";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Courtroom courtroom = new Courtroom(
                        rs.getInt("CourtroomNumber"),
                        court.getRealDepartment(rs.getInt("DepartmentID"))
                );

                court.addCourtroom(courtroom);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadEmployeeDepartments() {
        String sql = "SELECT * FROM EmployeeDepartment ORDER BY EmployeeID, DepartmentID";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Department dep = court.getRealDepartment(rs.getInt("DepartmentID"));
                Employee emp = court.getRealEmployee(rs.getInt("EmployeeID"));

                if (dep != null && emp != null) {
                    court.addEmployeeToDepartment(dep, emp);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadCases() {
        String sql = "SELECT * FROM Cases";

        List<CaseSeed> seeds = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                CaseSeed seed = new CaseSeed();
                seed.caseCode = rs.getString("CaseCode");
                seed.caseKind = rs.getString("CaseKind");
                seed.openedDate = rs.getDate("OpenedDate");
                seed.caseStatus = rs.getString("CaseStatus");
                seed.caseSpecialization = rs.getString("CaseSpecialization");
                seed.accusedId = rs.getInt("AccusedID");
                seed.lawyerId = rs.getInt("LawyerID");
                seeds.add(seed);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        seeds.sort(Comparator.comparingInt(DatabaseLoader::extractCaseNumber));

        for (CaseSeed seed : seeds) {
            try {
                Accused accused = court.getRealAccused(seed.accusedId);
                Lawyer lawyer = court.getRealLawyer(seed.lawyerId);
                Status status = Status.valueOf(seed.caseStatus);
                Specialization specialization = Specialization.valueOf(seed.caseSpecialization);

                if ("FinancialCase".equals(seed.caseKind)) {
                    FinancialRow row = financialRows.get(seed.caseCode);
                    if (row == null) continue;

                    FinancialCase c = new FinancialCase(
                            accused,
                            seed.openedDate,
                            status,
                            specialization,
                            lawyer,
                            null,
                            row.lossesAmount,
                            row.damagedItem
                    );
                    court.addCase(c);

                } else if ("CriminalCase".equals(seed.caseKind)) {
                    CriminalRow row = criminalRows.get(seed.caseCode);
                    if (row == null) continue;

                    Person victim = buildStandalonePerson(row.victimPersonId);

                    CriminalCase c = new CriminalCase(
                            accused,
                            seed.openedDate,
                            status,
                            specialization,
                            lawyer,
                            null,
                            victim,
                            row.crimeScene,
                            row.crimeTool
                    );
                    court.addCase(c);

                } else if ("FamilyCase".equals(seed.caseKind)) {
                    FamilyRow row = familyRows.get(seed.caseCode);
                    if (row == null) continue;

                    Person victim = buildStandalonePerson(row.victimPersonId);

                    FamilyCase c = new FamilyCase(
                            accused,
                            seed.openedDate,
                            status,
                            specialization,
                            lawyer,
                            null,
                            victim,
                            row.relationType
                    );
                    court.addCase(c);
                }

            } catch (NegativeNumberOfLossesAmountException | FutureDateException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static void loadDocuments() {
        String sql = "SELECT * FROM Document ORDER BY DocumentID";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Case c = court.getRealCase(rs.getString("CaseCode"));
                if (c == null) continue;

                Document doc = new Document(
                        rs.getString("Title"),
                        rs.getString("Content"),
                        rs.getDate("IssuedDate"),
                        c
                );

                court.addDocument(doc);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadMeetings() {
        String sql = "SELECT * FROM Meeting ORDER BY MeetingID";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Case c = court.getRealCase(rs.getString("CaseCode"));
                Courtroom courtroom = court.getRealCourtroom(rs.getInt("CourtroomNumber"));
                if (c == null || courtroom == null) continue;

                Time meetingTime = rs.getTime("MeetingTime");

                Meeting meeting = new Meeting(
                        rs.getDate("MeetingDate"),
                        meetingTime,
                        courtroom,
                        c
                );

                court.addMeeting(meeting);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadTestimonies() {
        String sql = "SELECT * FROM Testimony ORDER BY TestimonyID";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Case c = court.getRealCase(rs.getString("CaseCode"));
                Witness witness = court.getRealWitness(rs.getInt("WitnessID"));
                if (c == null || witness == null) continue;

                Testimony testimony = new Testimony(
                        c,
                        rs.getString("TestimonyContent"),
                        witness
                );

                court.addTestimony(testimony);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadVerdicts() {
        String sql = "SELECT * FROM Verdict ORDER BY VerdictID";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Judge judge = court.getRealJudge(rs.getInt("JudgeID"));
                Case c = court.getRealCase(rs.getString("CaseCode"));
                if (judge == null || c == null) continue;

                Verdict verdict = new Verdict(
                        rs.getString("VerdictSummary"),
                        rs.getDate("IssuedDate"),
                        judge,
                        c,
                        null
                );

                court.addVerdict(verdict);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void loadAppeals() {
        String sql = "SELECT * FROM Appeal ORDER BY AppealID";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Verdict currentVerdict = court.getRealVerdict(rs.getInt("CurrentVerdictID"));
                Verdict newVerdict = court.getRealVerdict(rs.getInt("NewVerdictID"));
                if (currentVerdict == null || newVerdict == null) continue;

                Appeal appeal = new Appeal(
                        rs.getString("AppealSummary"),
                        rs.getDate("AppealDate"),
                        currentVerdict,
                        newVerdict
                );

                court.addAppeal(appeal);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static int extractCaseNumber(CaseSeed seed) {
        return extractCaseNumber(seed.caseCode);
    }

    private static int extractCaseNumber(String code) {
        if (code == null || code.length() < 2) return Integer.MAX_VALUE;
        try {
            return Integer.parseInt(code.substring(1));
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }

    private static Person buildStandalonePerson(int personId) throws FutureDateException {
        PersonRow p = personRows.get(personId);
        if (p == null) {
            return null;
        }

        return new Person(
                p.personId,
                p.firstName,
                p.lastName,
                p.birthDate,
                p.address,
                p.phoneNumber,
                p.email,
                p.gender
        );
    }

    private static class PersonRow {
        int personId;
        String firstName;
        String lastName;
        java.util.Date birthDate;
        String address;
        String phoneNumber;
        String email;
        Gender gender;
    }

    private static class FinancialRow {
        String caseCode;
        double lossesAmount;
        String damagedItem;
    }

    private static class CriminalRow {
        String caseCode;
        int victimPersonId;
        String crimeScene;
        String crimeTool;
    }

    private static class FamilyRow {
        String caseCode;
        int victimPersonId;
        String relationType;
    }

    private static class CaseSeed {
        String caseCode;
        String caseKind;
        java.util.Date openedDate;
        String caseStatus;
        String caseSpecialization;
        int accusedId;
        int lawyerId;
    }
}