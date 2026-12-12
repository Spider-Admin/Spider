/*
  Copyright 2026 Spider-Admin@Z+d9Knmjd3hQeeZU6BOWPpAAxxs

  Licensed under the Apache License, Version 2.0 (the "License");
  you may not use this file except in compliance with the License.
  You may obtain a copy of the License at

  http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing, software
  distributed under the License is distributed on an "AS IS" BASIS,
  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
  See the License for the specific language governing permissions and
  limitations under the License.
*/

package org.spider.output;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spider.Settings;
import org.spider.Spider;
import org.spider.data.Freesite;
import org.spider.data.Key;

import freemarker.template.TemplateException;

public class OutputDatabase extends OutputBase {

	private static final Logger log = LoggerFactory.getLogger(OutputDatabase.class);

	private static final Pattern DATABASE_DUMP_DATE_PATTERN = Pattern
			.compile("CHK@.*?/.*?-(\\d{4}-\\d{2}-\\d{2})\\.sql\\.7z$");

	public OutputDatabase(Connection connection) throws SQLException {
		super(connection);

		Freesite spiderFreesite = storage.getFreesite(new Key(settings.getString(Settings.OUTPUT_SPIDER_KEY)));
		Freesite sfwSpiderFreesite = storage.getFreesite(new Key(settings.getString(Settings.OUTPUT_SFW_SPIDER_KEY)),
				false);
		Freesite cleanSpiderFreesite = storage
				.getFreesite(new Key(settings.getString(Settings.OUTPUT_CLEAN_SPIDER_KEY)), false);

		params.put("spiderFreesite", spiderFreesite);
		params.put("sfwSpiderFreesite", sfwSpiderFreesite);
		params.put("cleanSpiderFreesite", cleanSpiderFreesite);
		params.put("title", "Database");
	}

	public void writeFreesite(Boolean isRelease) throws IOException, SQLException, TemplateException {
		log.info("Writing database dump freesite");
		super.writeFreesite(isRelease);

		log.info("Loading content");
		ArrayList<String> allKeys = storage.getAllDatabaseDumps();
		HashMap<Integer, HashMap<LocalDate, String>> keyMapRaw = new HashMap<>();
		for (String key : allKeys) {
			Matcher matcher = DATABASE_DUMP_DATE_PATTERN.matcher(key);
			if (!matcher.find()) {
				log.warn("{} is no known database dump, key is ignored!", key);
				continue;
			}
			LocalDate date = LocalDate.parse(matcher.group(1), Spider.EXPORT_DATE_FORMATTER);
			Integer year = date.getYear();
			if (!keyMapRaw.containsKey(year)) {
				keyMapRaw.put(year, new HashMap<LocalDate, String>());
			}
			HashMap<LocalDate, String> keysRaw = keyMapRaw.get(year);
			keysRaw.put(date, key);
		}

		ArrayList<Integer> years = new ArrayList<>(keyMapRaw.keySet());
		years.sort(Collections.reverseOrder());

		LinkedHashMap<String, ArrayList<String>> keyMap = new LinkedHashMap<>();
		for (Integer year : years) {
			HashMap<LocalDate, String> keysRaw = keyMapRaw.get(year);

			ArrayList<LocalDate> dates = new ArrayList<>(keysRaw.keySet());
			dates.sort(Collections.reverseOrder());

			ArrayList<String> keys = new ArrayList<>();
			for (LocalDate date : dates) {
				keys.add(keysRaw.get(date));
			}
			keyMap.put(year.toString(), keys);
		}

		params.put("databaseDumps", keyMap);
		writePage("Database", "index.htm", "database.ftlh");
		copyFile("style.css");
		copyFile("activelink.png");
	}
}
