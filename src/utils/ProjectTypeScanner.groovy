package utils

class ProjectTypeScanner implements Serializable {
    private final def steps

    ProjectTypeScanner(steps) {
        this.steps = steps
    }

    Map scan() {
        if (steps.fileExists('package.json')) {
            Map manifest = steps.readJSON(
                file: 'package.json',
                returnPojo: true
            )

            boolean react = manifest.dependencies?.containsKey('react') ||
                            manifest.devDependencies?.containsKey('react')

            if (react) {
                boolean yarn = steps.fileExists('yarn.lock')
                boolean npm = steps.fileExists('package-lock.json') ||
                              steps.fileExists('npm-shrinkwrap.json')

                if (yarn && npm) {
                    steps.error('Found both Yarn and npm lockfiles')
                }

                return [
                    type: 'React',
                    runtime: 'Node.js',
                    tool: yarn ? 'Yarn' : 'npm'
                ]
            }
        }

        if (steps.fileExists('pom.xml') &&
            steps.readFile('pom.xml').contains('org.springframework')) {
            return [type: 'Spring', runtime: 'Java', tool: 'Maven']
        }

        for (String file : ['build.gradle', 'build.gradle.kts']) {
            if (steps.fileExists(file) &&
                steps.readFile(file).contains('org.springframework')) {
                return [type: 'Spring', runtime: 'Java', tool: 'Gradle']
            }
        }

        steps.error('Could not detect a React or Spring project')
    }
}