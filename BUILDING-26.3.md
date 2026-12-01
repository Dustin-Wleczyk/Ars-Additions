# Building for Minecraft 26.3

Use Java 25, Bash, Git and the checked-in Gradle wrapper. Build and publish Ars Nouveau from their 26.3 review checkouts into an empty file Maven repository first. Start with the [Ars Nouveau build guide](https://github.com/Dustin-Wleczyk/Ars-Nouveau/blob/review/26.3-prism/BUILDING-26.3.md), including its Nuggets bootstrap. For unpublished review branches, read the same guide in the local Ars Nouveau review checkout.

This command builds and publishes to that same caller-selected repository.

```sh
bash gradlew --no-daemon "-ParsPortRepository=$repository" clean build test publishMavenJavaPublicationToArsPortRepository
```

The default repository is `ars-26.3-maven` under Gradle user home. Keep different revisions with identical Maven versions in different repositories. 
