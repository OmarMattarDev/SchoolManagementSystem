package com.schoolmanagement.application;

import com.schoolmanagement.config.DatabaseConnection;
import com.schoolmanagement.model.Attendance;
import com.schoolmanagement.model.Classroom;
import com.schoolmanagement.model.Enrollment;
import com.schoolmanagement.model.Grade;
import com.schoolmanagement.model.Student;
import com.schoolmanagement.model.Subject;
import com.schoolmanagement.model.Teacher;
import com.schoolmanagement.model.TeacherSubject;
import com.schoolmanagement.model.User;
import com.schoolmanagement.model.enums.AccountStatus;
import com.schoolmanagement.model.enums.AttendanceStatus;
import com.schoolmanagement.model.enums.ExamType;
import com.schoolmanagement.model.enums.StudentStatus;
import com.schoolmanagement.model.enums.UserRole;
import com.schoolmanagement.report.AcademicPerformanceReport;
import com.schoolmanagement.report.AttendanceReport;
import com.schoolmanagement.report.StudentEnrollmentReport;
import com.schoolmanagement.report.UserStaffReport;
import com.schoolmanagement.service.AttendanceService;
import com.schoolmanagement.service.ClassroomService;
import com.schoolmanagement.service.EnrollmentService;
import com.schoolmanagement.service.GradeService;
import com.schoolmanagement.service.StudentService;
import com.schoolmanagement.service.SubjectService;
import com.schoolmanagement.service.TeacherService;
import com.schoolmanagement.service.TeacherSubjectService;
import com.schoolmanagement.service.UserService;
import com.schoolmanagement.workflow.EnrollmentWorkflow;
import com.schoolmanagement.workflow.OnboardingWorkflow;
import com.schoolmanagement.workflow.TeachingAssignmentWorkflow;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        printBanner("SCHOOL MANAGEMENT SYSTEM - JDBC & LAYERED ARCHITECTURE DEMO");

        try (Connection connection = DatabaseConnection.getConnection()) {

            printSuccess("Connected to MySQL Database successfully.");

            // Initialize Services
            UserService userService = new UserService(connection);
            StudentService studentService = new StudentService(connection);
            TeacherService teacherService = new TeacherService(connection);
            ClassroomService classroomService = new ClassroomService(connection);
            SubjectService subjectService = new SubjectService(connection);
            EnrollmentService enrollmentService = new EnrollmentService(connection);
            TeacherSubjectService teacherSubjectService = new TeacherSubjectService(connection);
            GradeService gradeService = new GradeService(connection);
            AttendanceService attendanceService = new AttendanceService(connection);

            // Initialize Workflows
            OnboardingWorkflow onboardingWorkflow = new OnboardingWorkflow(connection);
            EnrollmentWorkflow enrollmentWorkflow = new EnrollmentWorkflow(connection);
            TeachingAssignmentWorkflow teachingWorkflow = new TeachingAssignmentWorkflow(connection);

            // Initialize Reports
            UserStaffReport userStaffReport = new UserStaffReport(connection);
            StudentEnrollmentReport enrollmentReport = new StudentEnrollmentReport(connection);
            AcademicPerformanceReport academicReport = new AcademicPerformanceReport(connection);
            AttendanceReport attendanceReport = new AttendanceReport(connection);


            // =========================================================================
            // 1. ADMIN & ONBOARDING WORKFLOW (ATOMIC USER + PROFILE CREATION)
            // =========================================================================
            printSection("1. ADMIN REGISTRATION & ATOMIC ONBOARDING WORKFLOW");

            User admin = userService.registerUser(new User(
                    "admin_omar",
                    "omar.admin@school.edu",
                    "HASH_ADMIN_2026",
                    "Omar",
                    "Mattar",
                    UserRole.ADMIN
            ));
            printInfo("Registered Admin", admin.getFullName() + " (ID: " + admin.getUserId() + ")");

            Teacher teacher1 = onboardingWorkflow.registerTeacherAccount(
                    new User("t_khaled", "khaled.hassan@school.edu", "HASH_T1",
                            "Khaled", "Hassan", UserRole.TEACHER),
                    "Mathematics",
                    new BigDecimal("14500.00"),
                    LocalDate.of(2023, 9, 1)
            );

            Teacher teacher2 = onboardingWorkflow.registerTeacherAccount(
                    new User("t_sara", "sara.mahmoud@school.edu", "HASH_T2",
                            "Sara", "Mahmoud", UserRole.TEACHER),
                    "Computer Science",
                    new BigDecimal("16000.00"),
                    LocalDate.of(2024, 2, 15)
            );

            Teacher teacher3 = onboardingWorkflow.registerTeacherAccount(
                    new User("t_tarek", "tarek.adel@school.edu", "HASH_T3",
                            "Tarek", "Adel", UserRole.TEACHER),
                    "Physics",
                    new BigDecimal("15200.00"),
                    LocalDate.of(2022, 10, 10)
            );

            printSuccess("Onboarded 3 Teachers atomically (User + Teacher Profile):");
            printItem("Teacher #1 -> ID: " + teacher1.getTeacherId() + " | Spec: " + teacher1.getSpecialization() + " | Salary: $" + teacher1.getSalary());
            printItem("Teacher #2 -> ID: " + teacher2.getTeacherId() + " | Spec: " + teacher2.getSpecialization() + " | Salary: $" + teacher2.getSalary());
            printItem("Teacher #3 -> ID: " + teacher3.getTeacherId() + " | Spec: " + teacher3.getSpecialization() + " | Salary: $" + teacher3.getSalary());

            Student student1 = onboardingWorkflow.registerStudentAccount(
                    new User("s_youssef", "youssef.ali@school.edu", "HASH_S1",
                            "Youssef", "Ali", UserRole.STUDENT),
                    LocalDate.of(2009, 5, 14),
                    "Grade 10",
                    "+201001112233"
            );

            Student student2 = onboardingWorkflow.registerStudentAccount(
                    new User("s_mariam", "mariam.samir@school.edu", "HASH_S2",
                            "Mariam", "Samir", UserRole.STUDENT),
                    LocalDate.of(2009, 8, 22),
                    "Grade 10",
                    "+201004445566"
            );

            Student student3 = onboardingWorkflow.registerStudentAccount(
                    new User("s_nour", "nour.ibrahim@school.edu", "HASH_S3",
                            "Nour", "Ibrahim", UserRole.STUDENT),
                    LocalDate.of(2009, 11, 3),
                    "Grade 10",
                    "+201007778899"
            );

            Student student4 = onboardingWorkflow.registerStudentAccount(
                    new User("s_ziad", "ziad.hany@school.edu", "HASH_S4",
                            "Ziad", "Hany", UserRole.STUDENT),
                    LocalDate.of(2008, 3, 19),
                    "Grade 11",
                    "+201112223344"
            );

            printSuccess("Onboarded 4 Students atomically (User + Student Profile):");
            printItem("Student #1 -> ID: " + student1.getStudentId() + " | Level: " + student1.getGradeLevel() + " | Age: " + student1.getAge());
            printItem("Student #2 -> ID: " + student2.getStudentId() + " | Level: " + student2.getGradeLevel() + " | Age: " + student2.getAge());
            printItem("Student #3 -> ID: " + student3.getStudentId() + " | Level: " + student3.getGradeLevel() + " | Age: " + student3.getAge());
            printItem("Student #4 -> ID: " + student4.getStudentId() + " | Level: " + student4.getGradeLevel() + " | Age: " + student4.getAge());


            // =========================================================================
            // 2. CLASSROOMS & SUBJECTS SETUP
            // =========================================================================
            printSection("2. CLASSROOMS & SUBJECTS SETUP");

            Classroom class10A = classroomService.createClassroom(
                    new Classroom("Class 10-A", "2026-2027", 2)
            );
            Classroom class11B = classroomService.createClassroom(
                    new Classroom("Class 11-B", "2026-2027", 25)
            );

            printSuccess("Created Classrooms:");
            printItem(class10A.getClassroomName() + " (" + class10A.getAcademicYear() + ") -> Capacity: " + class10A.getCapacity());
            printItem(class11B.getClassroomName() + " (" + class11B.getAcademicYear() + ") -> Capacity: " + class11B.getCapacity());

            Subject math = subjectService.createSubject(
                    new Subject("math101", "Advanced Mathematics",
                            new BigDecimal("100.00"), "Algebra, Trigonometry, and Calculus")
            );
            Subject cs = subjectService.createSubject(
                    new Subject("cs102", "Computer Science & Java",
                            new BigDecimal("100.00"), "Object-Oriented Programming & Data Structures")
            );
            Subject physics = subjectService.createSubject(
                    new Subject("phys103", "General Physics",
                            new BigDecimal("50.00"), "Mechanics and Electromagnetism")
            );

            printSuccess("Created Subjects:");
            printItem(math.getSubjectCode() + " - " + math.getSubjectName() + " (Max Score: " + math.getMaxScore() + ")");
            printItem(cs.getSubjectCode() + " - " + cs.getSubjectName() + " (Max Score: " + cs.getMaxScore() + ")");
            printItem(physics.getSubjectCode() + " - " + physics.getSubjectName() + " (Max Score: " + physics.getMaxScore() + ")");


            // =========================================================================
            // 3. TEACHING ASSIGNMENT WORKFLOW & ATOMIC SCHEDULE REPLACEMENT
            // =========================================================================
            printSection("3. TEACHING ASSIGNMENT WORKFLOW");

            teachingWorkflow.assignTeacherToSubjectInClassroom(
                    teacher1.getTeacherId(), math.getSubjectId(), class10A.getClassroomId());
            teachingWorkflow.assignTeacherToSubjectInClassroom(
                    teacher2.getTeacherId(), cs.getSubjectId(), class10A.getClassroomId());

            printInfo("Initial Assignments for " + class10A.getClassroomName(),
                    teacherSubjectService.getAssignmentsByClassroom(class10A.getClassroomId()).size() + " subjects assigned.");

            List<TeacherSubject> updatedSchedule = List.of(
                    new TeacherSubject(teacher1.getTeacherId(), math.getSubjectId(), class10A.getClassroomId()),
                    new TeacherSubject(teacher2.getTeacherId(), cs.getSubjectId(), class10A.getClassroomId()),
                    new TeacherSubject(teacher3.getTeacherId(), physics.getSubjectId(), class10A.getClassroomId())
            );
            teachingWorkflow.replaceClassroomAssignments(class10A.getClassroomId(), updatedSchedule);

            printSuccess("Atomically replaced schedule for " + class10A.getClassroomName()
                    + " -> Now has " + teacherSubjectService.getAssignmentsByClassroom(class10A.getClassroomId()).size() + " active subjects.");


            // =========================================================================
            // 4. ENROLLMENT WORKFLOW & CAPACITY ENFORCEMENT
            // =========================================================================
            printSection("4. STUDENT ENROLLMENT WORKFLOW & CAPACITY GUARD");

            Enrollment e1 = enrollmentWorkflow.enrollStudentInClassroom(
                    student1.getStudentId(), class10A.getClassroomId());
            Enrollment e2 = enrollmentWorkflow.enrollStudentInClassroom(
                    student2.getStudentId(), class10A.getClassroomId());
            Enrollment e3 = enrollmentWorkflow.enrollStudentInClassroom(
                    student4.getStudentId(), class11B.getClassroomId());

            printSuccess("Enrolled Students:");
            printItem("Enrollment #" + e1.getEnrollmentId() + " -> Student ID " + e1.getStudentId() + " in " + class10A.getClassroomName());
            printItem("Enrollment #" + e2.getEnrollmentId() + " -> Student ID " + e2.getStudentId() + " in " + class10A.getClassroomName());
            printItem("Enrollment #" + e3.getEnrollmentId() + " -> Student ID " + e3.getStudentId() + " in " + class11B.getClassroomName());

            try {
                enrollmentWorkflow.enrollStudentInClassroom(
                        student3.getStudentId(), class10A.getClassroomId());
            } catch (IllegalStateException ex) {
                printGuard("Capacity Limit Blocked Enrollment -> " + ex.getMessage());
            }

            class10A.setCapacity(10);
            classroomService.updateClassroom(class10A);
            Enrollment e4 = enrollmentWorkflow.enrollStudentInClassroom(
                    student3.getStudentId(), class10A.getClassroomId());
            printSuccess("Expanded Class 10-A capacity to 10 & enrolled Student ID " + e4.getStudentId() + " successfully.");


            // =========================================================================
            // 5. RECORDING GRADES & ATTENDANCE + VALIDATION CHECKS
            // =========================================================================
            printSection("5. GRADES & ATTENDANCE RECORDING");

            gradeService.recordGrade(new Grade(student1.getStudentId(), math.getSubjectId(),
                    ExamType.MIDTERM, new BigDecimal("92.50"), "Excellent analytical skills"), math.getMaxScore());
            gradeService.recordGrade(new Grade(student1.getStudentId(), cs.getSubjectId(),
                    ExamType.FINAL, new BigDecimal("96.00"), "Top Java project"), cs.getMaxScore());
            gradeService.recordGrade(new Grade(student1.getStudentId(), physics.getSubjectId(),
                    ExamType.QUIZ, new BigDecimal("44.00"), "Strong grasp of mechanics"), physics.getMaxScore());

            gradeService.recordGrade(new Grade(student2.getStudentId(), math.getSubjectId(),
                    ExamType.MIDTERM, new BigDecimal("84.00"), "Very good progress"), math.getMaxScore());
            gradeService.recordGrade(new Grade(student2.getStudentId(), cs.getSubjectId(),
                    ExamType.FINAL, new BigDecimal("89.50"), "Clean code implementation"), cs.getMaxScore());

            gradeService.recordGrade(new Grade(student3.getStudentId(), math.getSubjectId(),
                    ExamType.MIDTERM, new BigDecimal("42.00"), "Needs extra practice"), math.getMaxScore());
            gradeService.recordGrade(new Grade(student3.getStudentId(), physics.getSubjectId(),
                    ExamType.QUIZ, new BigDecimal("21.00"), "Below passing threshold"), physics.getMaxScore());

            gradeService.recordGrade(new Grade(student4.getStudentId(), cs.getSubjectId(),
                    ExamType.ASSIGNMENT, new BigDecimal("91.00"), "Well-structured solution"), cs.getMaxScore());

            printSuccess("Recorded 8 student grades across Mathematics, CS, and Physics.");

            try {
                gradeService.recordGrade(new Grade(student2.getStudentId(), physics.getSubjectId(),
                        ExamType.FINAL, new BigDecimal("75.00"), "Invalid score"), physics.getMaxScore());
            } catch (IllegalArgumentException ex) {
                printGuard("Max Score Validation Blocked Grade -> " + ex.getMessage());
            }

            LocalDate day1 = LocalDate.now().minusDays(2);
            LocalDate day2 = LocalDate.now().minusDays(1);

            attendanceService.recordAttendance(new Attendance(
                    student1.getStudentId(), class10A.getClassroomId(), day1, AttendanceStatus.PRESENT, null));
            attendanceService.recordAttendance(new Attendance(
                    student1.getStudentId(), class10A.getClassroomId(), day2, AttendanceStatus.PRESENT, null));

            attendanceService.recordAttendance(new Attendance(
                    student2.getStudentId(), class10A.getClassroomId(), day1, AttendanceStatus.PRESENT, null));
            attendanceService.recordAttendance(new Attendance(
                    student2.getStudentId(), class10A.getClassroomId(), day2, AttendanceStatus.LATE, "Arrived 10 mins late"));

            attendanceService.recordAttendance(new Attendance(
                    student3.getStudentId(), class10A.getClassroomId(), day1, AttendanceStatus.ABSENT, "Medical excuse pending"));
            attendanceService.recordAttendance(new Attendance(
                    student3.getStudentId(), class10A.getClassroomId(), day2, AttendanceStatus.EXCUSED, "Doctor note submitted"));

            attendanceService.recordAttendance(new Attendance(
                    student4.getStudentId(), class11B.getClassroomId(), day1, AttendanceStatus.PRESENT, null));

            printSuccess("Recorded 7 attendance entries across classrooms.");

            // Brief pause so stored timestamps strictly precede subsequent reads
            Thread.sleep(1000);


            // =========================================================================
            // 6. UPDATES, STATUS MANAGEMENT & STREAM API QUERIES
            // =========================================================================
            printSection("6. UPDATES, STATUS MANAGEMENT & STREAM API QUERIES");

            teacher1.setSalary(new BigDecimal("15800.00"));
            teacherService.updateTeacher(teacher1);
            printInfo("Updated Teacher Salary", "Khaled Hassan new salary -> $" + teacher1.getSalary());

            studentService.changeStudentStatus(student3.getStudentId(), StudentStatus.SUSPENDED);
            userService.changeAccountStatus(student3.getUserId(), AccountStatus.SUSPENDED);
            printInfo("Updated Status", "Student ID " + student3.getStudentId() + " marked as SUSPENDED");

            printInfo("Student #1 Average Score", gradeService.calculateStudentAverage(student1.getStudentId()) + "%");
            printInfo("Student #1 Attendance Rate", attendanceService.calculateStudentAttendanceRate(student1.getStudentId()) + "%");
            printInfo("Top CS Student IDs", gradeService.getTopStudentIdsBySubject(cs.getSubjectId(), 2).toString());


            // =========================================================================
            // 7. ATOMIC TRANSACTION ROLLBACK DEMONSTRATION
            // =========================================================================
            printSection("7. ATOMIC TRANSACTION ROLLBACK TEST (ONBOARDING FAILURE)");

            int usersBeforeRollback = userStaffReport.getTotalUsersCount();
            printInfo("Users count BEFORE failed onboarding", String.valueOf(usersBeforeRollback));

            try {
                onboardingWorkflow.registerStudentAccount(
                        new User("ghost_user", "ghost@school.edu", "HASH_GHOST",
                                "Ghost", "Student", UserRole.STUDENT),
                        LocalDate.of(2010, 1, 1),
                        "Grade 9",
                        "123"
                );
            } catch (IllegalArgumentException ex) {
                printGuard("Profile Validation Failed -> " + ex.getMessage());
            }

            int usersAfterRollback = userStaffReport.getTotalUsersCount();
            boolean ghostUserExists = userService.findByUsername("ghost_user").isPresent();

            printInfo("Users count AFTER rollback", String.valueOf(usersAfterRollback));
            printSuccess("Transaction Rollback Verified -> Orphan user 'ghost_user' exists in DB? " + ghostUserExists);


            // =========================================================================
            // 8. EXECUTIVE ANALYTICS & SUMMARY REPORTS
            // =========================================================================
            printSection("8. SYSTEM ANALYTICS & FORMATTED REPORTS");

            System.out.println(userStaffReport.generateSummary());
            System.out.println(enrollmentReport.generateSummary());
            System.out.println(academicReport.generateSummary(3));
            System.out.println(attendanceReport.generateSummary());

            printBanner("DEMO COMPLETED SUCCESSFULLY - ALL LAYERS VERIFIED");

        } catch (SQLException ex) {
            System.err.println("\n[DATABASE ERROR] " + ex.getMessage());
            ex.printStackTrace();
        } catch (Exception ex) {
            System.err.println("\n[APPLICATION ERROR] " + ex.getMessage());
            ex.printStackTrace();
        }
    }


    // =========================================================================
    // CONSOLE FORMATTING HELPERS
    // =========================================================================
    private static void printBanner(String title) {
        String line = "=========================================================================";
        System.out.println("\n" + line);
        System.out.println("  " + title);
        System.out.println(line);
    }

    private static void printSection(String title) {
        System.out.println("\n-------------------------------------------------------------------------");
        System.out.println("  " + title);
        System.out.println("-------------------------------------------------------------------------");
    }

    private static void printSuccess(String message) {
        System.out.println("  [OK]    " + message);
    }

    private static void printInfo(String label, String value) {
        System.out.printf("  [INFO]  %-38s : %s%n", label, value);
    }

    private static void printItem(String item) {
        System.out.println("          -> " + item);
    }

    private static void printGuard(String message) {
        System.out.println("  [GUARD] " + message);
    }
}