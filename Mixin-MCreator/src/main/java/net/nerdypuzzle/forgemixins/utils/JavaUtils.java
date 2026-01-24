package net.nerdypuzzle.forgemixins.utils;

import net.nerdypuzzle.forgemixins.ui.IOptionComponentProvider;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class JavaUtils {
	public static List<IOptionComponentProvider> readAllExposedProperty(File mixinJavaClas) throws IOException {
		var lines = Files.readAllLines(mixinJavaClas.toPath());
		boolean unique = false;
		String comment = null;

		for (String line : lines) {
			String optimised = line.trim();
			if (optimised.startsWith("@Unique")) {
				unique = true;
			}
		}

		return new ArrayList<>();

	}

	public static boolean isUsingClientClass(File mixinJavaFile){
		try (BufferedReader bufferedReader = new BufferedReader(new FileReader(mixinJavaFile, Charset.defaultCharset()))) {
			String line;
			while ((line = bufferedReader.readLine()) != null) {
				if (line.startsWith("import")) {
					if (line.contains("client.")) {
						return true;
					}
				}
			}
		} catch (Exception e){
			e.printStackTrace();
		}
		return false;
	}
}
