#!/usr/bin/env bash

export JAVA_HOME=/data/jdk21

# 编译环境信息的native-image
${JAVA_HOME}/bin/javac -g:none src/test/java/EnvironmentProperties.java
${JAVA_HOME}/bin/native-image -cp src/test/java/ --initialize-at-build-time=EnvironmentProperties --no-fallback EnvironmentProperties envp
upx -9 envp
cp -f envp dist/

package_profile="aas"
[ -n "$1" ] && package_profile="$1"

case "${package_profile}" in
    dataEye)
        profile="prod,dataEye"
        ;;
    aas)
        profile="prod"
        ;;
    *)
        echo "Unknown profile: ${package_profile}"
        exit 1
        ;;
esac

mvn clean package -Dmaven.test.skip=true -P${profile}

rm -rf ./dist/*.jar
cp -rf ./target/*.jar ./dist/
