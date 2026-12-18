package com.travelassistant.config;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.XmlFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;

import javax.xml.stream.XMLInputFactory;

/**
 * Configures XML deserialization with DTD and external entities disabled to prevent XXE attacks.
 */
@Configuration
public class XmlSecurityConfig {
	@Bean
	public MappingJackson2XmlHttpMessageConverter mappingJackson2XmlHttpMessageConverter() {
		XMLInputFactory inputFactory = XMLInputFactory.newInstance();
		inputFactory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
		inputFactory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
		XmlMapper xmlMapper = new XmlMapper(new XmlFactory(inputFactory));
		xmlMapper.findAndRegisterModules();
		return new MappingJackson2XmlHttpMessageConverter(xmlMapper);
	}
}
