package net.nerdypuzzle.forgemixins.element;

import net.mcreator.element.GeneratableElement;
import net.mcreator.ui.init.L10N;
import net.mcreator.workspace.elements.ModElement;

public class NewMixin extends GeneratableElement {

    public String mixins;
    public boolean isClient = false;
    public String mixinClass = getModElement().getName();

	public String mixinBody = "";

    public NewMixin(ModElement element) {
        super(element);
        mixins = getModElement().getName() + "Mixin";
    }
    
    public String t(String key){
        return L10N.t(key);
    }

    public String getClassName(){
        return mixins;
    }
}