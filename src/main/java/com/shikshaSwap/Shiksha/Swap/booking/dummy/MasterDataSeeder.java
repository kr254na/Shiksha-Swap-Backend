//package com.shikshaSwap.Shiksha.Swap.booking.dummy;
//
//import com.shikshaSwap.Shiksha.Swap.booking.model.CourseCategory;
//import com.shikshaSwap.Shiksha.Swap.booking.model.Subject;
//import com.shikshaSwap.Shiksha.Swap.booking.repository.CategoryRepo;
//import com.shikshaSwap.Shiksha.Swap.booking.repository.SubjectRepo;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.Arrays;
//
//@Component
//public class MasterDataSeeder implements CommandLineRunner {
//
//    private final CategoryRepo categoryRepo;
//    private final SubjectRepo subjectRepo;
//
//    public MasterDataSeeder(CategoryRepo categoryRepo, SubjectRepo subjectRepo) {
//        this.categoryRepo = categoryRepo;
//        this.subjectRepo = subjectRepo;
//    }
//
//    @Override
//    @Transactional
//    public void run(String... args) throws Exception {
//        // Seed Categories first
//        if (categoryRepo.count() == 0) {
//            seedHierarchy();
//            System.out.println("Master data seeded successfully!");
//        } else {
//            System.out.println("Master data already exists, skipping seeding.");
//        }
//    }
//
//    private void seedHierarchy() {
//        // 1. Programming Category
//        CourseCategory programming = createCategory("Programming");
//        createSubjects(programming, "Java", "Python", "Dart", "C++");
//
//        // 2. UPSC Category
//        CourseCategory upsc = createCategory("UPSC");
//        createSubjects(upsc, "History", "Geography", "Polity", "Ethics");
//
//        // 3. School (ICSE/CBSE)
//        CourseCategory school = createCategory("ICSE/CBSE");
//        createSubjects(school, "Mathematics", "Physics", "Chemistry", "Biology");
//    }
//
//    private CourseCategory createCategory(String name) {
//        CourseCategory category = new CourseCategory();
//        category.setName(name);
//        return categoryRepo.save(category);
//    }
//
//    private void createSubjects(CourseCategory category, String... subjectNames) {
//        Arrays.stream(subjectNames).forEach(name -> {
//            Subject subject = new Subject();
//            subject.setName(name);
//            subject.setCategory(category);
//            subjectRepo.save(subject);
//        });
//    }
//}