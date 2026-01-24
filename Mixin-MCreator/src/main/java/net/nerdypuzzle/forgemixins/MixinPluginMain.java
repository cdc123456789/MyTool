package net.nerdypuzzle.forgemixins;

import freemarker.template.Template;
import net.mcreator.element.ModElementType;
import net.mcreator.generator.Generator;
import net.mcreator.generator.GeneratorFlavor;
import net.mcreator.generator.template.InlineTemplatesHandler;
import net.mcreator.generator.template.base.BaseDataModelProvider;
import net.mcreator.io.FileIO;
import net.mcreator.plugin.JavaPlugin;
import net.mcreator.plugin.Plugin;
import net.mcreator.plugin.PluginLoader;
import net.mcreator.plugin.events.PreGeneratorsLoadingEvent;
import net.mcreator.plugin.events.ui.ModElementGUIEvent;
import net.mcreator.plugin.events.workspace.MCreatorLoadedEvent;
import net.mcreator.ui.MCreator;
import net.mcreator.workspace.elements.ModElement;
import net.nerdypuzzle.forgemixins.element.NewMixin;
import net.nerdypuzzle.forgemixins.element.NewMixinGUI;
import net.nerdypuzzle.forgemixins.utils.JavaUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.InputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import java.util.Set;

import static net.mcreator.element.ModElementTypeLoader.register;

public class MixinPluginMain extends JavaPlugin {
	public static final Logger LOG = LogManager.getLogger("Mixin");

	public static ModElementType<NewMixin> mixinModElementType;

	public MixinPluginMain(Plugin plugin) {
		super(plugin);
		JavaPlugin parent = this;

		parent.addListener(ModElementGUIEvent.WhenSaving.class,event -> {
			reloadMixins(event.getMCreator().getGenerator(),event.getMCreator());
		});

		// Do you want to migrate it to the API? Please do not do it. API do not support ${modid}
		parent.addListener(MCreatorLoadedEvent.class, event -> {
			Generator currentGenerator = event.getMCreator().getGenerator();
			if (currentGenerator != null) {
				var generatorConfig = currentGenerator.getGeneratorConfiguration();
				if (generatorConfig.getGeneratorFlavor() == GeneratorFlavor.FORGE) {
					Set<String> fileNames = PluginLoader.INSTANCE.getResourcesInPackage(
							currentGenerator.getGeneratorName() + ".templates.modbase");
					Map<String, Object> dataModel = (new BaseDataModelProvider(
							event.getMCreator().getWorkspace().getGenerator())).provide();
					LOG.info(fileNames);
					for (String file : fileNames) {
						if (file.endsWith("mixin.gradle")) {
							LOG.info(file);
							InputStream stream = PluginLoader.INSTANCE.getResourceAsStream(file);
							File generatorFile = new File(event.getMCreator().getWorkspaceFolder(),
									file.replace(currentGenerator.getGeneratorName() + "/templates/modbase/", ""));
							File buildGradle = new File(event.getMCreator().getWorkspaceFolder(), "build.gradle");
							try {
								String contents = IOUtils.toString(stream, StandardCharsets.UTF_8);
								Template freemarkerTemplate = InlineTemplatesHandler.getTemplate(contents);
								StringWriter stringWriter = new StringWriter();
								freemarkerTemplate.process(dataModel, stringWriter,
										InlineTemplatesHandler.getConfiguration().getObjectWrapper());
								FileIO.writeStringToFile(stringWriter.getBuffer().toString(), generatorFile);
								if (!FileIO.readFileToString(buildGradle).contains("apply from: 'mixin.gradle'"))
									Files.writeString(buildGradle.toPath(), """
											if (file("mixin.gradle").exists())
											    apply from: 'mixin.gradle'
											""", StandardOpenOption.APPEND);
							} catch (Exception e) {
								throw new RuntimeException(e);
							}
						}
					}
				}
			}
		});

		parent.addListener(PreGeneratorsLoadingEvent.class, event -> {
			mixinModElementType = new ModElementType<>("newmixin", null, NewMixinGUI::new, NewMixin.class);
			register(mixinModElementType);
		});

		LOG.info("Mixins plugin was loaded");
	}


	private void reloadMixins(Generator currentGenerator, MCreator mcreator){
		var mixinRoot = new File(currentGenerator.getGeneratorPackageRoot(), "mixins");
		var mixins = mixinRoot.listFiles();
		if (mixins != null) {
			for (File file : mixins) {
				var name = file.getName();
				if (name.endsWith(".java")) {
					var className = name.substring(0, name.length() - 5);
					if (className.endsWith("Mixin")) {
						var elementName = className.substring(0, className.length() - 5);
						if (!mcreator.getWorkspace().containsModElement(elementName)) {
							ModElement modElement = new ModElement(mcreator.getWorkspace(),
									elementName, mixinModElementType);
							NewMixin mixin = new NewMixin(modElement);
							mixin.isClient = JavaUtils.isUsingClientClass(file);
							mcreator.getModElementManager().storeModElement(mixin);
							modElement.setCodeLock(true);
							mcreator.getWorkspace().addModElement(modElement);
						}
					}
				}
			}
		}
	}
}