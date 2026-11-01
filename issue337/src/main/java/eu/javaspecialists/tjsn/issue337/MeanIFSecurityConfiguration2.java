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

import module jakarta.servlet;
import module org.slf4j;
import module spring.beans;
import module spring.context;
import module spring.core;
import module spring.security.config;
import module spring.security.core;
import module spring.security.crypto;
import module spring.security.web;
import module spring.web;
import module spring.webmvc;
import org.springframework.security.config.Customizer;

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
public class MeanIFSecurityConfiguration2 {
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