#!/bin/bash
# Quick compilation and execution script for Hash Table Problems

echo "=========================================="
echo "Hash Table Problems - Build & Run Script"
echo "=========================================="
echo ""

# Check if we're in the right directory
if [ ! -d "src" ]; then
    echo "Error: 'src' directory not found. Please run this from the project root."
    exit 1
fi

cd src

echo "Step 1: Compiling all Java files..."
echo ""

# Compile each problem
for i in {1..10}; do
    echo "Compiling problem$i..."
    javac problem$i/*.java 2>/dev/null
    if [ $? -eq 0 ]; then
        echo "  ✓ problem$i compiled successfully"
    else
        echo "  ✗ problem$i compilation failed"
    fi
done

# Compile main runner
echo "Compiling AllProblemsRunner..."
javac AllProblemsRunner.java 2>/dev/null
if [ $? -eq 0 ]; then
    echo "  ✓ AllProblemsRunner compiled successfully"
else
    echo "  ✗ AllProblemsRunner compilation failed"
fi

echo ""
echo "Step 2: Running selected problem..."
echo ""

# Check command line argument
if [ "$1" == "" ]; then
    echo "Usage: bash run.sh [problem_number|all]"
    echo ""
    echo "Examples:"
    echo "  bash run.sh 1     - Run Problem 1"
    echo "  bash run.sh 5     - Run Problem 5"
    echo "  bash run.sh all   - Run all 10 problems"
    echo ""
    echo "Running all problems by default..."
    java AllProblemsRunner
else
    if [ "$1" == "all" ]; then
        java AllProblemsRunner
    else
        java AllProblemsRunner $1
    fi
fi

echo ""
echo "=========================================="
echo "Execution completed!"
echo "=========================================="
