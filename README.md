prima-page-viewer
=================

Java based viewer for PAGE XML files (layout + text content). Also supports ALTO XML, FineReader XML, and HOCR.

This fork ports [PRImA Page Viewer](https://github.com/PRImA-Research-Lab/prima-page-viewer) to use Gradle + Maven in a single repo instead of requiring Eclipse.
The [PRImA core libraries](https://github.com/PRImA-Research-Lab/prima-core-libs) are included as Git submodules. 

## Usage
```bash
git clone --recurse-submodules git@github.com:schineaj23/prima-page-viewer.git 
git submodule update --init --recursive
./gradlew build
./gradlew run
```
