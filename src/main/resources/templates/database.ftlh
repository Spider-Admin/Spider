<!DOCTYPE html>
<html lang="en">
	<@include.head/>
	<body>
		<h1><#if !isRelease>!Testing! </#if>${selfName} - ${title}</h1>
		<p>This freesite contains keys with all published database dumps of <a href="<@format.key freesite=spiderFreesite/>"><@format.title freesite=spiderFreesite/></a>, <a href="<@format.key freesite=cleanSpiderFreesite/>"><@format.title freesite=cleanSpiderFreesite/></a> and <a href="<@format.key freesite=sfwSpiderFreesite/>"><@format.title freesite=sfwSpiderFreesite/></a>. All indexes are using the same database, therefore there is only one dump per date.</p>
		<h2>Database dumps</h2>
		<#list databaseDumps?keys as year>
			<h3>${year}</h3>
			<textarea cols="125" rows="25" readonly="readonly">
			<#list databaseDumps[year] as key>${key}
			</#list>
			</textarea>
		</#list>

		<h3>2021</h3>
		<p>No database was exported in this year.</p>

		<h3>2020</h3>
		<p>No database was exported in this year.</p>

		<h2>Contact</h2>
		<@include.contact/>
		<p>I do not regularly read the email associated with GitHub.</p>

		<h2>License</h2>
		<p>${selfName} - ${title} by ${metaAuthor} is licensed under the <a href="https://www.apache.org/licenses/LICENSE-2.0">Apache License, Version 2.0</a>.</p>
	</body>
</html>
