To load environment variables from a .env file in IntelliJ IDEA on Windows, install the EnvFile plugin from the Marketplace and link your .env file inside your Run/Debug configuration. (Note: Newer versions of IntelliJ IDEA also support pointing directly to .env files in the native Environment variables field without a plugin). [1] (https://medium.com/@robel.sharma/set-env-file-in-the-intellij-idea-for-seamless-configuration-usage-33b4edf3922a), [2] (https://plugins.jetbrains.com/plugin/7861-envfile/), [3] (https://www.jetbrains.com/help/idea/program-arguments-and-environment-variables.html)

## Step 1: Install the EnvFile Plugin

1. Open Settings. Press Ctrl + Alt + S (or go to File > Settings in the top menu). [1] (https://www.jetbrains.com/help/idea/managing-plugins.html), [2] (https://www.diffblue.com/resources/how-to-install-plugins-in-intellij-idea-including-diffblue/)
2. Go to Plugins. Select Plugins from the left sidebar and ensure the Marketplace tab is active at the top. [1] (https://www.diffblue.com/resources/how-to-install-plugins-in-intellij-idea-including-diffblue/)
3. Search and Install. Type EnvFile in the search bar, locate the EnvFile plugin (by Borys Pierov), and click Install. [1] (https://plugins.jetbrains.com/plugin/7861-envfile/), [2] (https://medium.com/@robel.sharma/set-env-file-in-the-intellij-idea-for-seamless-configuration-usage-33b4edf3922a)
4. Restart the IDE. Click Restart IDE (or Apply > OK) when prompted so the plugin activates. [1] (https://medium.com/@robel.sharma/set-env-file-in-the-intellij-idea-for-seamless-configuration-usage-33b4edf3922a), [2] (https://www.diffblue.com/resources/how-to-install-plugins-in-intellij-idea-including-diffblue/)
(Optional) For syntax highlighting and autocomplete inside .env files, you can also search for and install the .env files plugin in the same Marketplace menu. [1] (https://plugins.jetbrains.com/plugin/9525--env-files/versions/stable/1068043)

Step 2: Create Your .env File

1. Create the file. Right-click your project's root folder in the Project tool window and select New > File.
2. Name it. Type .env and press Enter.
3. Add your variables. List your variables in KEY=VALUE format without using the export keyword:env
DB_URL=jdbc:postgresql://localhost:5432/mydb
API_KEY=your_secret_key_here
Use code with caution.
4. Exclude from Git. Add .env to your .gitignore file so you do not accidentally commit secrets. [1] (https://medium.com/@robel.sharma/set-env-file-in-the-intellij-idea-for-seamless-configuration-usage-33b4edf3922a)

Step 3: Attach the .env File to Your Run Configuration

1. Open Run Configurations. Click the run configuration dropdown in the top toolbar (next to the green Play icon) and select Edit Configurations.... [1] (https://www.jetbrains.com/help/idea/program-arguments-and-environment-variables.html)
2. Select your target. Choose your application's configuration from the left list (e.g., Application, Spring Boot, or JUnit). [1] (https://www.jetbrains.com/help/idea/program-arguments-and-environment-variables.html)
3. Enable EnvFile. Click the EnvFile tab near the top of the configuration window. (If you do not see the EnvFile tab immediately, click Modify options on the right side to check if it is listed, or verify the plugin is enabled under Settings > Plugins > Installed). [1] (https://intellij-support.jetbrains.com/hc/en-us/community/posts/10075122899986-How-to-use-env-or-envrc-files-to-pull-env-vars-for-run-debug-configurations), [2] (https://plugins.jetbrains.com/plugin/7861-envfile/)
4. Check the box. Check Enable EnvFile. [1] (https://plugins.jetbrains.com/plugin/7861-envfile/)
5. Add your file. Click the + icon on the right, choose .env file, browse to your .env file in your Windows project folder, and click OK. [1] (https://medium.com/@robel.sharma/set-env-file-in-the-intellij-idea-for-seamless-configuration-usage-33b4edf3922a), [2] (https://plugins.jetbrains.com/plugin/7861-envfile/)
6. Save. Click Apply and then OK. [1] (https://www.twilio.com/en-us/blog/set-up-env-variables-intellij-idea-java)
When you run or debug your application, IntelliJ IDEA will automatically inject those variables into your application's environment (accessible via System.getenv("VARIABLE_NAME") in Java). [1] (https://medium.com/@robel.sharma/set-env-file-in-the-intellij-idea-for-seamless-configuration-usage-33b4edf3922a), [2] (https://www.twilio.com/en-us/blog/set-up-env-variables-intellij-idea-java)
If you're using a specific framework (like Spring Boot) or a different run configuration type (like Maven or Gradle), let me know and I can share any extra setup steps needed for that environment.

## Checking the value of env file

Call System.getenv("VARIABLE_NAME") in Java to read and print any value loaded by the EnvFile plugin.
Using the example keys (DB_URL and API_KEY), here are two quick ways to check them depending on how you run your app.

Option 1: Plain Java (main method)

java
public class EnvCheck {
    public static void main(String[] args) {
        String dbUrl = System.getenv("DB_URL");
        String apiKey = System.getenv("API_KEY");

        System.out.println("DB_URL: " + dbUrl);
        System.out.println("API_KEY: " + apiKey);
    }
}
Use code with caution.

Option 2: Spring Boot Startup Check

If you're running a Spring Boot app, add a CommandLineRunner bean so it prints right after startup (and remove it once you confirm everything works so you don't log secrets):
java
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EnvCheckConfig {

    @Bean
    CommandLineRunner printEnvValues(
            @Value("${DB_URL:NOT_FOUND}") String dbUrl,
            @Value("${API_KEY:NOT_FOUND}") String apiKey) {
        return args -> {
            System.out.println("DB_URL (Spring): " + dbUrl);
            System.out.println("API_KEY (Spring): " + apiKey);
            System.out.println("DB_URL (System.getenv): " + System.getenv("DB_URL"));
        };
    }
}
Use code with caution.

Quick Troubleshooting If It Prints null or NOT_FOUND

1. Match the key name exactly, including uppercase/lowercase letters.
2. Remove spaces around = in your .env file (use API_KEY=abc123, not API_KEY = abc123).
3. Confirm you clicked the green Run button for the same Run Configuration where you added .env under EnvFile.
If it still prints null, share your key names (with fake values) and how you launch the app so I can spot what's blocking it.

