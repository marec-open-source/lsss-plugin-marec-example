# MAREC example LSSS plugin

This project contains an LSSS plugin with various examples.

## Preparations

Set the environment variable `LSSS_SOURCE_DIR` to the directory where the
[LSSS source code](https://github.com/marec-open-source/lsss)
is checked out, and execute:

```shell
./gradlew prepareLsssSourceDir
```

## Running LSSS from this project

For running LSSS from this project, execute:

```shell
./gradlew runLsss
```

## Building the plugin distribution zip

For building the plugin zip file, execute:

```shell
./gradlew distZip
```

The result is `build/distributions/lsssPluginMarecExample.zip`.

## Installing the plugin in LSSS

For installing the plugin in LSSS, unzip `lsssPluginMarecExample.zip`
in `$HOME/.ApplicationData/lsss/plugins`.
After unzipping the plugin jar file should be located at
`$HOME/.ApplicationData/lsss/plugins/marecExample/lib/lsssPluginMarecExample.jar`.
