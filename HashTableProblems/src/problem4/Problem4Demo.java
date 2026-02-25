package problem4;

/**
 * Demo for Problem 4: Plagiarism Detection System
 */
public class Problem4Demo {
    public static void main(String[] args) {
        System.out.println("=== Problem 4: Plagiarism Detection System ===\n");
        
        // Create detector with 5-grams
        PlagiarismDetector detector = new PlagiarismDetector(5);
        
        // Sample documents in database
        String essay1 = "Machine learning is a subset of artificial intelligence that focuses " +
                "on learning from data. It enables systems to improve their performance " +
                "without being explicitly programmed. Deep learning uses neural networks " +
                "to process complex patterns.";
        
        String essay2 = "Artificial intelligence encompasses machine learning and deep learning. " +
                "Machine learning allows computers to learn from data through algorithms. " +
                "Deep learning uses multiple layer neural networks for computation.";
        
        String essay3 = "Climate change impacts global warming and environmental sustainability. " +
                "Rising temperatures affect ocean levels and biodiversity worldwide. " +
                "Renewable energy sources provide sustainable alternatives to fossil fuels.";
        
        String essay4 = "Quantum computing uses quantum mechanics principles for computation. " +
                "Unlike classical computers, quantum computers use qubits instead of bits. " +
                "This can potentially solve complex problems exponentially faster.";
        
        // Add documents to database
        detector.addDocument("essay_089", essay1);
        detector.addDocument("essay_090", essay2);
        detector.addDocument("essay_091", essay3);
        detector.addDocument("essay_092", essay4);
        
        System.out.println("Database initialized with 4 documents\n");
        
        // Test 1: Query similar to essay1 (potential plagiarism)
        System.out.println("Test 1: Analyzing essay with high similarity to essay_089");
        String queryEssay1 = "Machine learning is a subset of artificial intelligence that " +
                "focuses on learning from data. It enables systems to improve without " +
                "explicit programming.";
        
        PlagiarismDetector.AnalysisResult result1 = detector.analyzeDocument("essay_123", queryEssay1);
        System.out.println(result1);
        System.out.println("Plagiarism Status: " + (result1.isPlagiarismDetected() ? 
            "🚨 DETECTED" : "✓ CLEAR") + "\n");
        
        // Test 2: Query similar to essay2 (definite plagiarism)
        System.out.println("Test 2: Analyzing essay with very high similarity to essay_090");
        String queryEssay2 = "Machine learning allows computers to learn from data through algorithms. " +
                "Deep learning uses multiple layer neural networks for computation. " +
                "Artificial intelligence encompasses machine learning and deep learning.";
        
        PlagiarismDetector.AnalysisResult result2 = detector.analyzeDocument("essay_124", queryEssay2);
        System.out.println(result2);
        System.out.println("Plagiarism Status: " + (result2.isPlagiarismDetected() ? 
            "🚨 DETECTED" : "✓ CLEAR") + "\n");
        
        // Test 3: Original essay (no plagiarism)
        System.out.println("Test 3: Analyzing original essay");
        String queryEssay3 = "Python is a popular programming language used in data science, " +
                "web development, and automation. Its simple syntax makes it accessible " +
                "to beginners while being powerful for experienced developers.";
        
        PlagiarismDetector.AnalysisResult result3 = detector.analyzeDocument("essay_125", queryEssay3);
        System.out.println(result3);
        System.out.println("Plagiarism Status: " + (result3.isPlagiarismDetected() ? 
            "🚨 DETECTED" : "✓ CLEAR") + "\n");
        
        // Test 4: Partially similar essay
        System.out.println("Test 4: Analyzing essay with partial similarity");
        String queryEssay4 = "Renewable energy and sustainable alternatives are important " +
                "for environmental sustainability. Climate change requires action to " +
                "address fossil fuels and global warming.";
        
        PlagiarismDetector.AnalysisResult result4 = detector.analyzeDocument("essay_126", queryEssay4);
        System.out.println(result4);
        System.out.println("Plagiarism Status: " + (result4.isPlagiarismDetected() ? 
            "🚨 DETECTED" : "✓ CLEAR") + "\n");
        
        // Test 5: Performance test with large documents
        System.out.println("Test 5: Performance Analysis");
        StringBuilder largeDoc = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            largeDoc.append("Machine learning and artificial intelligence are transforming " +
                "the technology industry with deep learning applications. ");
        }
        
        long startTime = System.currentTimeMillis();
        PlagiarismDetector.AnalysisResult resultPerf = detector.analyzeDocument("essay_large", 
            largeDoc.toString());
        long endTime = System.currentTimeMillis();
        
        System.out.println("Analyzed large document (" + largeDoc.length() + " characters)");
        System.out.println("Processing time: " + (endTime - startTime) + " ms");
        System.out.println("Extracted N-grams: " + resultPerf.extractedNgrams);
        System.out.println("Matches found: " + resultPerf.matches.size());
    }
}
