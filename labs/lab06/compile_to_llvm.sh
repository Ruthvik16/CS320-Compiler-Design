#!/bin/bash

# Check if a filename was provided
if [ $# -ne 1 ]; then
    echo "Usage: $0 <source_file.c>"
    exit 1
fi

# Get the base name without extension
SRC="$1"
BASENAME=$(basename "$SRC" .c)
OUTFILE="${BASENAME}.ll"

# Compile to LLVM IR
clang -S -emit-llvm "$SRC" -o "$OUTFILE"

# Report success
if [ $? -eq 0 ]; then
    echo "✅ LLVM IR written to $OUTFILE"
else
    echo "❌ Failed to compile $SRC"
fi
