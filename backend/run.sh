#!/bin/bash

# Set Java 21 as the active version
export JAVA_HOME=$(/usr/libexec/java_home -v 21)

echo "Using Java version:"
java -version

# Run the Maven command
mvn "$@"
