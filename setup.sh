#!/bin/bash
set -e

# Check if user is sudo, because of installing packages
if [[ $EUID -ne 0 ]]; then
   echo -e "[\e[31m-\e[0m] This script must be run with sudo."
   exit 1
fi

# Cool method to show download process
run_with_spinner() {
    "$@" > /dev/null &
    PID=$!
    while kill -0 $PID 2>/dev/null; do
        for dots in "." ".." "..."; do
            printf "\r[\e[32m+\e[0m]%s   " " $dots"
            sleep 0.4
        done
    done
    wait $PID
    STATUS=$?
    printf "\r\033[K"
    return $STATUS
}

# Store variables to execute commands as the non-root user
ORIGINAL_USER=${SUDO_USER:-$(whoami)}
USER_HOME=$(eval echo "~$SUDO_USER")
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ARCH=$(uname -m)

# Download Java and other stuff
echo -e "[\e[32m+\e[0m] Updating system and installing required packages"
run_with_spinner apt-get update -qq
run_with_spinner apt-get install -y openjdk-21-jdk wget curl tar bash maven -qq
run_with_spinner apt-get clean -qq
echo -e "[\e[32m+\e[0m] \e[32mDONE\e[0m"

# Setup tomcat as regular user, not root
echo -e "[\e[32m+\e[0m] Setting up Apache Tomcat"
# Create ~/tomcat if not exists, and then unzip tomcat there
if [[ ! -d "$USER_HOME/tomcat" ]]; then
    run_with_spinner sudo -u "$ORIGINAL_USER" mkdir "$USER_HOME/tomcat"
fi
run_with_spinner sudo -u "$ORIGINAL_USER" tar -xzf "$SCRIPT_DIR/dependencies/apache-tomcat-10.1.49.tar.gz" -C "$USER_HOME/tomcat" --strip-components=1
# Make directory for /example and the logging filter
run_with_spinner sudo -u "$ORIGINAL_USER" mkdir -p "$USER_HOME/tomcat/webapps/ROOT/WEB-INF/classes/org/example"
# Enable annotation scanning
run_with_spinner sudo -u "$ORIGINAL_USER" sed -i 's/metadata-complete="true"/metadata-complete="false"/g' "$USER_HOME/tomcat/webapps/ROOT/WEB-INF/web.xml"
# Compile CodeServlet.java into tomcat
run_with_spinner sudo -u "$ORIGINAL_USER" javac "$SCRIPT_DIR/Injection-techniques/Servlet-Vuln/CodeServlet.java" -cp "$USER_HOME/tomcat/lib/servlet-api.jar" -d "$USER_HOME/tomcat/webapps/ROOT/WEB-INF/classes/"
# Start tomcat
run_with_spinner sudo -u "$ORIGINAL_USER" "$USER_HOME/tomcat/bin/startup.sh"
echo -e "[\e[32m+\e[0m] \e[32mDONE\e[0m"