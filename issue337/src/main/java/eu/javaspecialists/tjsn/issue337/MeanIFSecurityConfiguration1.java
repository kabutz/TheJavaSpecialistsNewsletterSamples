/*
 * Copyright 2000-2026 Heinz Max Kabutz
 * All rights reserved.
 *
 * From The Java Specialists' Newsletter (https://www.javaspecialists.eu)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *  https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package eu.javaspecialists.tjsn.issue337;

import jakarta.servlet.FilterChain; // jakarta.servlet
import jakarta.servlet.ServletException; // jakarta.servlet
import jakarta.servlet.http.HttpServletRequest; // jakarta.servlet
import jakarta.servlet.http.HttpServletResponse; // jakarta.servlet
import org.slf4j.Logger; // org.slf4j
import org.slf4j.LoggerFactory; // org.slf4j
import org.springframework.beans.BeansException; // spring.beans
import org.springframework.context.annotation.Bean; // spring.context
import org.springframework.context.annotation.Configuration; // spring.context
import org.springframework.context.annotation.Primary; // spring.context
import org.springframework.core.annotation.Order; // spring.core
import org.springframework.security.authentication.AuthenticationProvider; // spring.security.core
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // spring.security.core
import org.springframework.security.authentication.dao.DaoAuthenticationProvider; // spring.security.core
import org.springframework.security.config.Customizer; // spring.security.config
import org.springframework.security.config.annotation.web.builders.HttpSecurity; // spring.security.config
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity; // spring.security.config
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer; // spring.security.config
import org.springframework.security.core.Authentication; // spring.security.core
import org.springframework.security.core.authority.SimpleGrantedAuthority; // spring.security.core
import org.springframework.security.core.context.SecurityContextHolder; // spring.security.core
import org.springframework.security.core.userdetails.UserDetails; // spring.security.core
import org.springframework.security.core.userdetails.UserDetailsService; // spring.security.core
import org.springframework.security.core.userdetails.UsernameNotFoundException; // spring.security.core
import org.springframework.security.crypto.password.PasswordEncoder; // spring.security.crypto
import org.springframework.security.web.SecurityFilterChain; // spring.security.web
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // spring.security.web
import org.springframework.security.web.authentication.logout.LogoutHandler; // spring.security.web
import org.springframework.web.context.support.WebApplicationContextUtils; // spring.web
import org.springframework.web.filter.OncePerRequestFilter; // spring.web
import org.springframework.web.servlet.support.RequestContextUtils; // spring.webmvc
import org.springframework.web.util.UriComponentsBuilder; // spring.web

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
public class MeanIFSecurityConfiguration1 {
    FilterChain a0;
    ServletException a1;
    HttpServletRequest a2;
    HttpServletResponse a3;
    Logger a4;
    LoggerFactory a5;
    BeansException a6;
    Bean a7;
    Configuration a8;
    Primary a9;
    Order b0;
    AuthenticationProvider b1;
    UsernamePasswordAuthenticationToken b2;
    DaoAuthenticationProvider b3;
    Customizer b4;
    HttpSecurity b5;
    EnableWebSecurity b6;
    AbstractHttpConfigurer b7;
    Authentication b8;
    SimpleGrantedAuthority b9;
    SecurityContextHolder c0;
    UserDetails c1;
    UserDetailsService c2;
    UsernameNotFoundException c3;
    PasswordEncoder c4;
    SecurityFilterChain c5;
    UsernamePasswordAuthenticationFilter c6;
    LogoutHandler c7;
    WebApplicationContextUtils c8;
    OncePerRequestFilter c9;
    RequestContextUtils d0;
    UriComponentsBuilder d1;
}