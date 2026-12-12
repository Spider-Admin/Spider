/*
  Copyright 2020 - 2026 Spider-Admin@Z+d9Knmjd3hQeeZU6BOWPpAAxxs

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
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spider.Settings;
import org.spider.data.Freesite;
import org.spider.data.Key;

import freemarker.template.TemplateException;

public class OutputIndex extends OutputBase {

	private static final Logger log = LoggerFactory.getLogger(OutputIndex.class);

	private enum Page {
		ONLINE, ONLINE_IMG, FMS, FMS_IMG, GIT, SONE, OFFLINE, FAQ
	};

	private static final String GIT_CATEGORY = "Git-Repository-Using-Dgof";

	private static HashMap<Page, String> filenames;
	private static HashMap<Page, String> titles;
	private static HashMap<Page, String> templateNames;

	static {
		filenames = new HashMap<>();
		filenames.put(Page.ONLINE, "index.htm");
		filenames.put(Page.ONLINE_IMG, "index-img.htm");
		filenames.put(Page.FMS, "fms.htm");
		filenames.put(Page.FMS_IMG, "fms-img.htm");
		filenames.put(Page.GIT, "git.htm");
		filenames.put(Page.SONE, "sone.htm");
		filenames.put(Page.OFFLINE, "offline.htm");
		filenames.put(Page.FAQ, "faq.htm");

		titles = new HashMap<>();
		titles.put(Page.ONLINE, "");
		titles.put(Page.ONLINE_IMG, "Online (Gallery)");
		titles.put(Page.FMS, "FMS");
		titles.put(Page.FMS_IMG, "FMS (Gallery)");
		titles.put(Page.GIT, "Git");
		titles.put(Page.SONE, "Sone");
		titles.put(Page.OFFLINE, "Offline");
		titles.put(Page.FAQ, "About / FAQ");

		templateNames = new HashMap<>();
		templateNames.put(Page.ONLINE, "index.ftlh");
		templateNames.put(Page.ONLINE_IMG, "gallery.ftlh");
		templateNames.put(Page.FMS, "index.ftlh");
		templateNames.put(Page.FMS_IMG, "gallery.ftlh");
		templateNames.put(Page.GIT, "index.ftlh");
		templateNames.put(Page.SONE, "index.ftlh");
		templateNames.put(Page.OFFLINE, "index.ftlh");
		templateNames.put(Page.FAQ, "faq.ftlh");
	}

	public OutputIndex(Connection connection) throws SQLException {
		super(connection);

		Freesite selfSourceFreesite = storage.getFreesite(new Key(settings.getString(Settings.INDEX_SOURCE_KEY)));
		Freesite publishFreesite = storage.getFreesite(new Key(settings.getString(Settings.FAQ_PUBLISH_KEY)), false);
		Freesite jsiteFreesite = storage.getFreesite(new Key(settings.getString(Settings.FAQ_JSITE_KEY)), false);

		List<String> hiddenCategories = settings.getHiddenCategories();
		List<String> warningCategories = settings.getStringList(Settings.CATEGORIES_WARNING);
		Collections.sort(hiddenCategories);
		Collections.sort(warningCategories);

		String databaseKeyRaw = settings.getString(Settings.INDEX_DATABASE_KEY);
		Key databaseKey = new Key(databaseKeyRaw);
		Freesite databaseFreesite = null;
		if (databaseKey.isUSK()) {
			databaseFreesite = storage.getFreesite(databaseKey);
		}

		params.put("selfSourceFreesite", selfSourceFreesite);
		params.put("selfDatabaseKey", databaseKeyRaw);
		params.put("selfDatabaseFreesite", databaseFreesite);
		params.put("faqAbout", settings.getString(Settings.FAQ_ABOUT));
		params.put("publishFreesite", publishFreesite);
		params.put("jsiteFreesite", jsiteFreesite);
		params.put("hiddenCategories", hiddenCategories);
		params.put("warningCategories", warningCategories);
	}

	private void writeFreesiteIndex(ArrayList<Freesite> freesiteList, Page type)
			throws IOException, TemplateException, SQLException {
		log.info("Write index for {}", type);

		Iterator<Freesite> iterator = freesiteList.iterator();
		while (iterator.hasNext()) {
			Freesite freesite = iterator.next();
			Boolean shouldRemove = false;
			if (freesite.getCrawled() == null) {
				shouldRemove = true;
			} else {
				switch (type) {
				case ONLINE:
					if (!freesite.isOnline() || freesite.isFMS() || freesite.isSone()
							|| freesite.getCategory().contains(GIT_CATEGORY)) {
						shouldRemove = true;
					}
					break;
				case ONLINE_IMG:
					if (!freesite.isOnline() || freesite.isFMS() || freesite.isSone()
							|| freesite.getCategory().contains(GIT_CATEGORY) || !freesite.hasActiveLink()) {
						shouldRemove = true;
					}
					break;
				case FMS:
					if (!freesite.isOnline() || !freesite.isFMS()) {
						shouldRemove = true;
					}
					break;
				case FMS_IMG:
					if (!freesite.isOnline() || !freesite.isFMS() || !freesite.hasActiveLink()) {
						shouldRemove = true;
					}
					break;
				case GIT:
					if (!freesite.isOnline() || !freesite.getCategory().contains(GIT_CATEGORY)) {
						shouldRemove = true;
					}
					break;
				case SONE:
					if (!freesite.isOnline() || !freesite.isSone()) {
						shouldRemove = true;
					}
					break;
				case OFFLINE:
					if (freesite.isOnline()) {
						shouldRemove = true;
					}
					break;
				case FAQ:
					break;
				}
			}
			if (shouldRemove) {
				iterator.remove();
			}
		}

		params.put("freesiteList", freesiteList);

		// TODO Show details about In (and Out?). Which freesite links to a freesite?
		writePage(type);
	}

	private void writePage(Page type) throws IOException, TemplateException, SQLException {
		params.put("outputType", type);
		writePage(titles.get(type), filenames.get(type), templateNames.get(type));
	}

	public void writeFreesite(Boolean isRelease) throws IOException, SQLException, TemplateException {
		log.info("Writing freesite-index");
		super.writeFreesite(isRelease);

		log.info("Loading content");
		ArrayList<Freesite> freesiteList = storage.getAllFreesite(true);

		List<String> hiddenCategories = settings.getHiddenCategories();

		Integer countOnline = 0;
		Iterator<Freesite> iterator = freesiteList.iterator();
		while (iterator.hasNext()) {
			Boolean isHidden = false;
			Freesite freesite = iterator.next();
			for (String category : hiddenCategories) {
				if ((category.isEmpty() && freesite.getCategory().isEmpty())
						|| (!category.isEmpty() && freesite.getCategory().contains(category))) {
					isHidden = true;
				}
			}
			if (isHidden) {
				iterator.remove();
			} else if (freesite.isOnline() != null && freesite.isOnline()) {
				countOnline = countOnline + 1;
			}
		}

		params.put("countTotal", freesiteList.size());
		params.put("countOnline", countOnline);

		writeFreesiteIndex(new ArrayList<Freesite>(freesiteList), Page.ONLINE);
		writeFreesiteIndex(new ArrayList<Freesite>(freesiteList), Page.ONLINE_IMG);
		writeFreesiteIndex(new ArrayList<Freesite>(freesiteList), Page.FMS);
		writeFreesiteIndex(new ArrayList<Freesite>(freesiteList), Page.FMS_IMG);
		writeFreesiteIndex(new ArrayList<Freesite>(freesiteList), Page.GIT);
		writeFreesiteIndex(new ArrayList<Freesite>(freesiteList), Page.SONE);
		writeFreesiteIndex(new ArrayList<Freesite>(freesiteList), Page.OFFLINE);
		writePage(Page.FAQ);

		log.info("Copy static files");
		copyFile("style.css");
		copyFile("activelink.png");
	}

	@Override
	public void close() throws SQLException {
		super.close();
	}
}
