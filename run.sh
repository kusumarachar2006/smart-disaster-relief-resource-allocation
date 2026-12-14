#!/bin/bash

# Navigate to the script's directory
cd "$(dirname "$0")"

echo "================================================="
echo " Smart Disaster Relief Resource Allocation System"
echo "================================================="

# Check Java Compiler
if ! command -v javac &> /dev/null; then
    echo "Error: 'javac' (Java Compiler) was not found. Please install JDK 17 or higher."
    exit 1
fi

# Create bin directory
mkdir -p bin

# Compile Java files
echo "Compiling source files..."
javac -d bin src/*.java

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    
    # Check if run argument is provided
    if [ "$1" == "test" ]; then
        echo "Running CLI Algorithm Test..."
        echo "-------------------------------------------------"
        java -cp bin AlgorithmTest
    else
        echo "Launching Swing Desktop Application..."
        echo "-------------------------------------------------"
        java -cp bin DisasterReliefApp
    fi
else
    echo "Error: Compilation failed."
    exit 1
fi
