# Spider

Spider crawls freesites in [Hyphanet](https://www.hyphanet.org/), extracts various information and stores the collected data in a database. Based on this database, Spider generates the three indexes Spider, Clean-Spider and Gentle Weaver.

## Indexes

- [Spider](http://localhost:8888/USK@nLTpFO0hKAp9AaaChDzk~hA95CRPOipmVjilxEVrwl4,68PXzK2-NeGmyyjz8lyWXRqvWBkuUfl0QAWMyyyjKRw,AQACAAE/spider/645/) [^1] is an uncensored index containing almost all discovered freesites.
- [Clean-Spider](http://localhost:8888/USK@5ijbfKSJ4kPZTRDzq363CHteEUiSZjrO-E36vbHvnIU,ZEZqPXeuYiyokY2r0wkhJr5cy7KBH9omkuWDqSC6PLs,AQACAAE/clean-spider/554/) [^1] is a censored index that hides illegal content.
- [Gentle Weaver](http://localhost:8888/USK@vl06Fb1XuqxOPAremAXxe2P89D7~sAQvIt1X-r2HzDw,GFURsB422HTZ4k9OM8M9CHLnaSkdUjlEZmsse9XX0-M,AQACAAE/sfw-spider/162/) [^1] is a lightly censored index that hides pornographic content.

For more details about hidden content, refer to the "About / FAQ" page in each index.

## Database

The freesite [Spider - Database](http://localhost:8888/USK@-nBg4wrsA8fSoTGCqFb0kZjAetx4V61VemQlfvJ4GB0,K~v87jvyRl85a4U6mfI8L6ByNIp4Vn~0PwSzuRNgzus,AQACAAE/spider-database/55/) [^1] provides access to the database used to generate all three indexes. It includes all published database dumps since 2022.

## Requirements

- [OpenJDK](https://openjdk.org/) 17 or newer.
- [Hyphanet](https://www.hyphanet.org/)

## Build

1. Download the source code and extract it.
2. Open a command prompt in the root-directory of the extracted source code.
3. Run the following command: `gradlew distZip`. This will create the zip-archive `build/distributions/Spider.zip`.
4. Extract the generated zip-archive.

## Important files

### Activelink

All [activelink](https://github.com/hyphanet/wiki/wiki/Activelink) images can be found in the folder `activelink`.

- activelink.xcf = Activelink for Spider
- activelink-clean.xcf = Activelink for Clean-Spider
- activelink-sfw.xcf = Activelink for Gentle Weaver
- activelink-source.xcf = Activelink for the source code of Spider
- activelink-database.xcf = Activelink for the database dumps of Spider

The xcf files can be opened with [GIMP](https://www.gimp.org/).

### Settings

All settings files can be found in the folder `src/main/dist`.

- spider.properties = Settings file for Spider
- spider-clean.properties = Settings file for Clean-Spider
- spider-sfw.properties = Settings file for Gentle Weaver
- spider-database.properties = Settings file for the database dumps of Spider

Spider always uses the settings file `spider.properties`. To use a different configuration, rename the corresponding settings file to `spider.properties`.

## Run

### First start

Before the first use, initialize the database with `bin/spider init`. Alternatively, use an existing database dump as described in the [Database](#database) section.

### Tasks

Maintaining and updating the indexes requires several different tasks. These tasks can either be executed individually using `bin/spider <taskname>` or as a task list. Run `bin/spider help` for an overview of all available tasks and their usage.

For each new edition of the indexes, the following tasks are executed:

- delete-database-exports
- reset-all-highlight
- update-online 60
- crawl
- update-offline
- crawl
- ~~reset-all-offline~~
- ~~crawl~~
- add-freesite-from-fms
- add-freesite-from-frost
- crawl
- update-online
- crawl
- export-database

The `reset-all-offline` and subsequent `crawl` tasks were originally used to retry temporarily unavailable freesites. Since Spider has been running for several years, freesites that are still offline are unlikely to become available again. Therefore, these tasks are no longer used.

### Task list

Run the above tasks as task list using `bin/spider run-task-list`. Spider will execute each task in the given order one by another. Additionally Spider will save the state such that you can interrupt the process at any time and can continue where you previously interrupted it. You can restart the task list with `bin/spider reset-task-list` (once the task list is finished it will automatically reset itself) and show the current progress with `bin/spider show-task-list`.

## Publish the freesite

Before publishing a freesite with jSite, you have to generate it using one of the following tasks:

- output-test = Generates the test-output for the index. It contains the IDs of all freesites and clickable absolute links.
- output-release = Generates the release-output for the index. This version is meant to published in Hyphanet.
- output-database-test = Generates the test-output for the database-dumps. It contains clickable absolute links.
- output-database-release =  Generates the release-output for the database-dumps. This version is meant to published in Hyphanet.

I used [jSite](http://localhost:8888/USK@1waTsw46L9-JEQ8yX1khjkfHcn--g0MlMsTlYHax9zQ,oYyxr5jyFnaTsVGDQWk9e3ddOWGKnqEASxAk08MHT2Y,AQACAAE/jSite/20/) [^1] to publish my indexes. Just create a new project for each index in jSite and publish it with `java -cp path/to/jSite/jSite-0.14-jar-with-dependencies.jar de.todesbaum.jsite.main.CLI --project=<projectname>`.

Additionally I shared the private key of Clean-Spider with ArneBab, Bombe, xor and nextgens. I splitted the private key with [ssss](http://point-at-infinity.org/ssss/) using `ssss-split -t 2 -n 4` and send one part to each of them. You need at least 2 parts to recover the private key.

## Set up a development environment

1. Clone the repository: `git clone https://github.com/Spider-Admin/Spider.git`.
2. Change into the cloned repository directory.
3. Copy all files from `src/main/dist` to the current directory.
4. Open the project as a Gradle project in your IDE.

## Contact

Author: Spider-Admin

Freemail: spider-admin@tlc66lu4eyhku24wwym6lfczzixnkuofsd4wrlgopp6smrbojf3a.freemail [^2]

Frost: Spider-Admin@Z+d9Knmjd3hQeeZU6BOWPpAAxxs

FMS: Spider-Admin

Sone: [Spider-Admin](http://localhost:8888/Sone/viewSone.html?sone=msXvLpwmDqprlrYZ5ZRZyi7VUcWQ~Wisznv9JkQuSXY) [^1]

I do not regularly read the email associated with GitHub.

## License

Spider by Spider-Admin@Z+d9Knmjd3hQeeZU6BOWPpAAxxs is licensed under the [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0).

[^1]: Link requires a running Hyphanet node at http://localhost:8888/
[^2]: Freemail requires a running Hyphanet node
