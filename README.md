# ![favicon.ico](pillow%2Fsrc%2Fmain%2Fresources%2FMETA-INF%2Fresources%2Ffavicon.ico)&nbsp;ajamas Project

###### _Something I threw together while lounging in pajamas_


[![License-Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-282661)](https://www.apache.org/licenses/LICENSE-2.0)&nbsp;
[![OpenJDK-Temurin-21](https://img.shields.io/badge/OpenJDK-Temurin--21-ff0063)](https://adoptium.net/temurin/releases/?os=any&arch=any&version=21)&nbsp;
[![Builder-Maven-3.9.5](https://img.shields.io/badge/Builder-Maven--3.9.5-3766bb)](https://mvnrepository.com)&nbsp;
[![Framework-Spring-6](https://img.shields.io/badge/Framework-Spring--6-6DB33F)](https://spring.io/projects/spring-framework)&nbsp;
[![Registry-Nacos-2.4.3](https://img.shields.io/badge/Deployment-Kubernetes--1.32.2-4c63de)](https://github.com/alibaba/nacos/releases/tag/2.4.3)

> This is a test project as well as a simple practice that can be referenced. [pajamas-project-test](https://github.com/rehyouka/pajamas-project-test)

----------

### Hierarchy

```
parent                          -> The parent of other modules, which is also the child of spring-boot-starter-parent.
├── bom                         -> It's all about the dependencies-management.
├── autoconfigure               -> Out of box = autoconfigure + daydream module.
├── daydream                    -> These modules can be practical or just for fun.
│   ├── auth                    -> RBAC in Practice: Model & Database.
│   ├── captcha                 -> A thin encapsulation for Google Kaptcha.
│   ├── ctx                     -> Enhancements to Spring’s core capabilities, e.g. context, aop, bean, etc.
│   ├── jdbc                    -> An embedded database and its transaction and jpa supports.
│   ├── kv                      -> Not only redis client.
│   ├── mvc                     -> Several efforts have been made to make webmvc easier to use.
│   └── strtmpl                 -> Inspiration come from JDK 21 StringTemplate, based on java.text.MessageFormat.
├── pillow                      -> The helper to coding is like a pillow to sleep, right?
└── unpkg                       -> Something that doesn't exist in the jar package.
    ├── imgs 
    ├── intellij
    ├── scripts
    ├── setups                  -> documents on environment setup
    └── tutorials               -> documents on application building
```

### References

- [Git Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0)

- [IntelliJ IDEA - The IDE for Professional Development in Java and Kotlin](https://www.jetbrains.com/idea)