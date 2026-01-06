#!/usr/bin/env bash
set -e
mvn test
mvn exec:java -Dexec.mainClass="server.Main"
