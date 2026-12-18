# Console HTML Links

## Introduction

Console HTML Links is a Jenkins plugin that automatically renders HTML anchor tags (`<a href="...">`) as clickable hyperlinks in Jenkins build console output.

By default, Jenkins displays HTML tags as plain text in its console output. This plugin allows build scripts to generate clickable links with custom labels instead of displaying long URLs.

For example, the following console output:

```html
<a href="https://example.com/job/MyJob/123/">View Build</a>
```

Is rendered as a clickable link:

[View Build](https://example.com/job/MyJob/123/)

### Features

- Automatically recognizes HTML anchor tags in console output.
- Displays custom link labels instead of long URLs.
- Supports HTTP and HTTPS links.
- Supports multiple links on the same line.
- Works with Jenkins Freestyle and Pipeline jobs.
- Requires no additional configuration.
- Preserves the original console log content.
- Leaves unsupported HTML tags unchanged.
- Validates URLs to prevent unsafe URL schemes such as `javascript:`.

The plugin modifies only how console output is displayed in the Jenkins web interface. The underlying build logs remain unchanged.

## Getting started

### Installation

Install the plugin through the Jenkins Plugin Manager once it is available in the Jenkins Update Center.

Alternatively, install it manually:

1. Download the `.hpi` file from the [GitHub Releases](https://github.com/Quotenbanane/console-html-links-plugin/releases) page.
2. Navigate to **Manage Jenkins → Plugins → Advanced settings**.
3. Under **Deploy Plugin**, upload the `.hpi` file.
4. Restart Jenkins if required.

No additional configuration is necessary.

### Usage

Simply print an HTML anchor tag to the build console.

The plugin automatically recognizes supported anchor tags and renders them as clickable links.

#### Jenkins Pipeline

Example using a declarative Jenkins Pipeline:

```groovy
pipeline {
    agent any

    stages {
        stage('Build') {
            steps {
                echo 'Starting build...'

                echo '<a href="https://example.com/job/MyJob/123/">View Build</a>'

                echo 'Build completed.'
            }
        }
    }
}
```

The console displays a clickable **View Build** link instead of the complete URL.

#### Freestyle Jobs (Windows Batch)

When using Windows batch scripts, special characters such as `<` and `>` must be escaped using `^`.

```bat
@echo off
echo ^<a href="https://example.com"^>Visit Example^</a^>
```

The console displays a clickable **Visit Example** link.

#### Multiple Links

Multiple HTML links can be printed on the same line:

```groovy
echo '<a href="https://example.com">Example</a> and <a href="https://www.jenkins.io">Jenkins</a>'
```

Both links are rendered independently.

### Supported HTML

The plugin supports simple HTML anchor tags:

```html
<a href="https://example.com">Example</a>
<a href='https://example.com'>Example</a>
<A HREF="https://example.com">Example</A>
```

Only HTTP and HTTPS URLs are supported.

Other HTML elements, unsupported attributes, and malformed anchor tags are not interpreted as HTML.

### Security

The plugin is designed to avoid rendering arbitrary HTML from build logs.

- Only HTTP and HTTPS URLs are accepted.
- URL attributes are validated and escaped.
- Link labels are HTML-escaped.
- Unsupported HTML remains escaped.
- Original console output is preserved.

The plugin does not enable arbitrary HTML rendering or JavaScript execution in the Jenkins console.

## Contributing

Contributions, bug reports, and feature requests are welcome.

Please refer to our [contribution guidelines](CONTRIBUTING.md) before submitting a pull request.

### Building from source

Requirements:

- Java 21
- Maven
- A compatible Jenkins development environment

Clone the repository:

```bash
git clone https://github.com/Quotenbanane/console-html-links-plugin.git
```

Navigate into the project:

```bash
cd console-html-links-plugin
```

Build the plugin:

```bash
mvn clean verify
```

The generated `.hpi` file can be found in the `target/` directory.

### Running Jenkins locally

Start a Jenkins development instance:

```bash
mvn hpi:run
```

Open:

http://localhost:8080/jenkins/

### Running tests

Execute the automated tests:

```bash
mvn test
```

Apply the project's Java formatting rules:

```bash
mvn spotless:apply
```

## LICENSE

Licensed under the MIT License. See [LICENSE](LICENSE).