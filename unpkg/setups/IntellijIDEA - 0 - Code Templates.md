# Live Templates

![live_templates_intellij_idea.png](..%2Fimgs%2Flive_templates_intellij_idea.png)

- Abbreviation

```text
*
```

----

- Description

```text
method comment
```

---

- Template text

```text
*$param$ $return$
 * @author $user$
 * @since $date$
 */
```

---

- Edit Variables...

param

```groovy
groovyScript("def result = '';def params = \"${_1}\".replaceAll('[\\\\[|\\\\]|\\\\s]', '').split(',').toList(); for(i = 0; i < params.size(); i++) {if(params[i] != '')result+='* @param ' + params[i] + ' ' + params[i] + ((i < params.size() - 1) ? '\\r\\n' : '')}; return result == '' ? null : '\\r\\n ' + result", methodParameters())
```

return

```groovy
groovyScript("return \"${_1}\" == 'void' ? null : '\\r\\n * @return ' + \"${_1}\"", methodReturnType())
```

user

```groovy
user()
```

date

```groovy
date()
```

# File and Code Templates


![file_and_code_templates_intellij_idea.png](..%2Fimgs%2Ffile_and_code_templates_intellij_idea.png)

```text
/**
 * @author ${USER}
 * @since ${DATE}
 */
```

### Unit Test Class Code Template

![unit_test_class_code_template_intellij_idea.png](..%2Fimgs%2Funit_test_class_code_template_intellij_idea.png)

- Code > Junit5 Test Class

```text
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

#parse("File Header.java")

@DisplayName("")
@SpringBootTest
public class $ {
    NAME
} {
        ${BODY}
        }
```

- Code > Junit5 Test Method

```text
@DisplayName("")
@Test
public void ${NAME}()throws Exception{
        ${BODY}
        }
```

# Copyright

![copyright_import_intellij_idea.png](..%2Fimgs%2Fcopyright_import_intellij_idea.png)

[intellij_idea_copyright.xml](..%2Fscripts%2Fintellij_idea_copyright.xml)

# Show Commit Options

![show_commit_options_intellij_idea.png](..%2Fimgs%2Fshow_commit_options_intellij_idea.png)