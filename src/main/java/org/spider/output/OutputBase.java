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

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Locale;
import java.util.TimeZone;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spider.Settings;
import org.spider.data.Freesite;
import org.spider.data.Key;
import org.spider.storage.Storage;
import org.spider.utility.DateUtility;

import freemarker.core.Environment;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import freemarker.template.utility.StandardCompress;

public class OutputBase implements AutoCloseable {

	private static final Logger log = LoggerFactory.getLogger(OutputBase.class);

	protected Configuration templateConfig;
	protected HashMap<String, Object> params;
	protected static StandardCompress outputCompress;

	protected Settings settings;

	protected Storage storage;

	protected String outputPath;

	static {
		outputCompress = StandardCompress.INSTANCE;
	}

	public OutputBase(Connection connection) throws SQLException {
		storage = new Storage(connection);
		settings = Settings.getInstance();

		templateConfig = new Configuration(Configuration.VERSION_2_3_35);
		templateConfig.setDefaultEncoding(settings.getCharset().name());
		templateConfig.setLocale(Locale.US);
		templateConfig.setDateTimeFormat("yyyy-MM-dd HH:mm:ss");
		templateConfig.setDateFormat("yyyy-MM-dd");
		templateConfig.setNumberFormat("0");
		templateConfig.setTimeZone(TimeZone.getTimeZone("UTC"));
		templateConfig.setClassForTemplateLoading(OutputBase.class, "/templates");
		templateConfig.addAutoImport("format", "/macros/format.ftlh");
		templateConfig.addAutoImport("include", "/macros/include.ftlh");

		Freesite selfFreesite = storage.getFreesite(new Key(settings.getString(Settings.INDEX_KEY)), false);
		selfFreesite.setEdition(selfFreesite.getEditionWithHint() + 1);
		Freesite fmsFreesite = storage.getFreesite(new Key(settings.getString(Settings.CONTACT_FMS_FREESITE)));

		params = new HashMap<>();
		params.put("metaAuthor", settings.getString(Settings.META_AUTHOR));
		params.put("metaDescription", settings.getString(Settings.META_DESCRIPTION));
		params.put("metaKeywords", settings.getString(Settings.META_KEYWORDS));
		params.put("author", settings.getString(Settings.CONTACT_AUTHOR));
		params.put("freemail", settings.getString(Settings.CONTACT_FREEMAIL));
		params.put("frost", settings.getString(Settings.CONTACT_FROST));
		params.put("fmsPublicKey", settings.getString(Settings.CONTACT_FMS_PUBLIC_KEY));
		params.put("fmsFreesite", fmsFreesite);
		params.put("sone", settings.getString(Settings.CONTACT_SONE));
		params.put("selfName", settings.getString(Settings.INDEX_NAME));
		params.put("selfFreesite", selfFreesite);
	}

	private void setMode(Boolean isRelease) {
		if (isRelease) {
			templateConfig.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
			outputPath = settings.getString(Settings.OUTPUT_PATH_RELEASE);
		} else {
			templateConfig.setTemplateExceptionHandler(TemplateExceptionHandler.HTML_DEBUG_HANDLER);
			outputPath = settings.getString(Settings.OUTPUT_PATH_TEST);
		}
	}

	protected void copyFile(String filename) throws IOException {
		String fullSourceFilename = settings.resolve(filename);
		String fullTargetFilename = settings.resolve(outputPath + filename);

		log.debug("Copy {} to {}", fullSourceFilename, fullTargetFilename);
		Files.copy(Paths.get(fullSourceFilename), Paths.get(fullTargetFilename), StandardCopyOption.REPLACE_EXISTING);
	}

	protected void writePage(String title, String filename, String templateName)
			throws IOException, TemplateException, SQLException {
		params.put("title", title);

		HashMap<String, Object> options = new HashMap<>();
		String fullFilename = settings.resolve(outputPath + filename);
		log.debug("Write {}", fullFilename);
		try (Writer writer = outputCompress.getWriter(
				new OutputStreamWriter(new FileOutputStream(fullFilename), settings.getCharset()), options)) {
			Template template = templateConfig.getTemplate(templateName);
			Environment env = template.createProcessingEnvironment(params, writer);
			env.setOutputEncoding(settings.getCharset().name());
			env.process();
		}
	}

	protected void writeFreesite(Boolean isRelease) throws IOException, SQLException, TemplateException {
		setMode(isRelease);

		String fullPath = settings.resolve(outputPath);
		log.debug("Create folder {}", fullPath);
		Files.createDirectories(Paths.get(fullPath));
		cleanOutputPath();

		String keyPrefix = "";
		if (!isRelease) {
			keyPrefix = "http://" + settings.getString(Settings.HYPHANET_HOST) + ":"
					+ settings.getInteger(Settings.HYPHANET_PORT_FPROXY);
		}

		params.put("isRelease", isRelease);
		params.put("lastUpdate", DateUtility.getNow());
		params.put("keyPrefix", keyPrefix);
	}

	private void cleanOutputPath() throws IOException {
		Path path = Paths.get(settings.resolve(outputPath));
		try (DirectoryStream<Path> files = Files.newDirectoryStream(path)) {
			for (Path file : files) {
				if (Files.isRegularFile(file)) {
					log.debug("Remove file {}", file);
					Files.delete(file);
				}
			}
		}
	}

	@Override
	public void close() throws SQLException {
		storage.close();
	}
}