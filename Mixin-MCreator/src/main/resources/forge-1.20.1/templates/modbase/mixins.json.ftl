  <#assign commons = []>
  <#assign clients = []>
  <#list w.getGElementsOfType("newmixin") as element>
  	<#if element.isClient == false>
  		<#assign commons = commons + [element]>
  	<#else>
		<#assign clients = clients + [element]>
  	</#if>
  </#list>
{
  "required": true,
  "package": "${package}.mixins",
  "compatibilityLevel": "JAVA_17",
  "refmap": "${modid}.refmap.json",
  "mixins": [<#list commons as element>"${element.getClassName()}"<#sep>,</#sep></#list>],
  "client": [<#list clients as element>"${element.getClassName()}"<#sep>,</#sep></#list>],
  "minVersion": "0.8.4"
}