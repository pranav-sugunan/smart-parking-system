#!/bin/bash
set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
TOMCAT_HOME=~/tomcat9
WARDIR=/tmp/parking-war

echo "=== Compiling Java sources ==="
cd "$PROJECT_DIR/backend"
find src -name "*.java" > sources.txt
javac -cp "/usr/share/java/servlet-api.jar:lib/mysql-connector.jar" -sourcepath src -d out @sources.txt
echo "Compilation successful."

echo "=== Building WAR ==="
rm -rf "$WARDIR"
mkdir -p "$WARDIR/WEB-INF/classes" "$WARDIR/WEB-INF/lib" "$WARDIR/css"
cp -r out/* "$WARDIR/WEB-INF/classes/"
cp resources/db.properties "$WARDIR/WEB-INF/classes/"
cp lib/mysql-connector.jar "$WARDIR/WEB-INF/lib/"
cp "$PROJECT_DIR/frontend/"*.html "$WARDIR/"
cp "$PROJECT_DIR/frontend/css/style.css" "$WARDIR/css/"
cp webapp/WEB-INF/web.xml "$WARDIR/WEB-INF/"
cd "$WARDIR" && jar cf /tmp/parking.war .
echo "WAR built."

echo "=== Deploying to Tomcat ==="
"$TOMCAT_HOME/bin/shutdown.sh" 2>/dev/null || true
sleep 1
rm -rf "$TOMCAT_HOME/webapps/ROOT" "$TOMCAT_HOME/webapps/ROOT.war" "$TOMCAT_HOME/work/Catalina"
cp /tmp/parking.war "$TOMCAT_HOME/webapps/ROOT.war"
"$TOMCAT_HOME/bin/startup.sh"

echo "Waiting for Tomcat to deploy..."
for i in $(seq 1 15); do
    if curl -s -o /dev/null -w "%{http_code}" http://localhost:8080 | grep -q "200"; then
        break
    fi
    sleep 1
done

echo ""
echo "=== Deploy complete! ==="
echo "Open in browser: http://localhost:8080"
