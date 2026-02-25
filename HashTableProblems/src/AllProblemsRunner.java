/**
 * Main runner class to execute all problem demos
 */
public class AllProblemsRunner {
    public static void main(String[] args) throws Exception {
        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║   Hash Table Problems - Complete Solution Suite                ║");
        System.out.println("║   10 Advanced Data Structure Implementations                    ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
        
        boolean runAll = args.length == 0 || args[0].equals("all");
        int problemNum = !runAll ? Integer.parseInt(args[0]) : 0;
        
        try {
            if (runAll || problemNum == 1) runProblem1();
            if (runAll || problemNum == 2) runProblem2();
            if (runAll || problemNum == 3) runProblem3();
            if (runAll || problemNum == 4) runProblem4();
            if (runAll || problemNum == 5) runProblem5();
            if (runAll || problemNum == 6) runProblem6();
            if (runAll || problemNum == 7) runProblem7();
            if (runAll || problemNum == 8) runProblem8();
            if (runAll || problemNum == 9) runProblem9();
            if (runAll || problemNum == 10) runProblem10();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void runProblem1() throws Exception {
        System.out.println("\n▶ Running Problem 1...\n");
        problem1.Problem1Demo.main(new String[]{});
        pause();
    }
    
    private static void runProblem2() throws Exception {
        System.out.println("\n▶ Running Problem 2...\n");
        problem2.Problem2Demo.main(new String[]{});
        pause();
    }
    
    private static void runProblem3() throws Exception {
        System.out.println("\n▶ Running Problem 3...\n");
        problem3.Problem3Demo.main(new String[]{});
        pause();
    }
    
    private static void runProblem4() throws Exception {
        System.out.println("\n▶ Running Problem 4...\n");
        problem4.Problem4Demo.main(new String[]{});
        pause();
    }
    
    private static void runProblem5() throws Exception {
        System.out.println("\n▶ Running Problem 5...\n");
        problem5.Problem5Demo.main(new String[]{});
        pause();
    }
    
    private static void runProblem6() throws Exception {
        System.out.println("\n▶ Running Problem 6...\n");
        problem6.Problem6Demo.main(new String[]{});
        pause();
    }
    
    private static void runProblem7() throws Exception {
        System.out.println("\n▶ Running Problem 7...\n");
        problem7.Problem7Demo.main(new String[]{});
        pause();
    }
    
    private static void runProblem8() throws Exception {
        System.out.println("\n▶ Running Problem 8...\n");
        problem8.Problem8Demo.main(new String[]{});
        pause();
    }
    
    private static void runProblem9() throws Exception {
        System.out.println("\n▶ Running Problem 9...\n");
        problem9.Problem9Demo.main(new String[]{});
        pause();
    }
    
    private static void runProblem10() throws Exception {
        System.out.println("\n▶ Running Problem 10...\n");
        problem10.Problem10Demo.main(new String[]{});
        pause();
    }
    
    private static void pause() {
        System.out.println("\n" + "=".repeat(70) + "\n");
    }
}
