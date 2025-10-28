# syntax=docker/dockerfile:1.3
FROM git.alem.kz:4567/devops/docker-images/maven-builder/settings as settings

FROM harbor.alem.kz/proxy/library/maven:3.9.4-amazoncorretto-21 as build

COPY --from=settings /settings.xml /settings.xml

COPY pom.xml .
COPY src src

RUN --mount=type=cache,target=/root/.m2/repository mvn --settings /settings.xml clean package -DskipTests

### application image ###
FROM harbor.alem.kz/proxy/library/amazoncorretto:21

#some firefox dependencies
RUN yum update -y && \
    yum install -y \
        tar \
        xz \
        which \
        wget \
        gtk3 \
        dbus-glib \
        libXt \
        xorg-x11-xauth \
        xorg-x11-server-Xvfb \
        gtk3 \
        libX11 \
        libXcomposite \
        libXcursor \
        libXdamage \
        libXext \
        libXi \
        libXtst \
        libXrandr \
        cups-libs \
        dbus-glib \
        GConf2 \
        alsa-lib \
        atk \
        pango \
        cairo \
        gdk-pixbuf2 \
        liberation-sans-fonts \
    && wget -O geckodriver.tar.gz https://github.com/mozilla/geckodriver/releases/download/v0.36.0/geckodriver-v0.36.0-linux64.tar.gz && \
    tar -xzf geckodriver.tar.gz -C /usr/local/bin && \
    chmod +x /usr/local/bin/geckodriver && \
    wget -O firefox.tar.xz "https://download-installer.cdn.mozilla.net/pub/firefox/releases/143.0/linux-x86_64/en-US/firefox-143.0.tar.xz" && \
    tar -xJf firefox.tar.xz -C /opt && \
    ln -s /opt/firefox/firefox /usr/local/bin/firefox && \
    yum clean all && \
    rm -rf /var/cahce/yum geckodriver.tar.gz firefox.tar.xz

WORKDIR /app
ENV TZ=Asia/Almaty
ENV JAVA_OPTS="-XX:StartFlightRecording=duration=60s,filename=/tmp/recording.jfr \
                              -XX:FlightRecorderOptions=stackdepth=128"
COPY --from=build target/*.jar app.jar

CMD ["sh", "-c", "xvfb-run --server-args='-screen 0 1920x1080x24 -noreset -ac' java -Duser.timezone=Asia/Almaty -jar /app/app.jar"]