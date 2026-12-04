def call(String message) {
    withCredentials([
        string(credentialsId: 'TELEGRAM_BOT_TOKEN', variable: 'BOT_TOKEN')
    ]) {
        String response = sh(
            label: 'Find Telegram destination',
            returnStdout: true,
            script: '''
                set +x
                printf 'url = "https://api.telegram.org/bot%s/getUpdates"\\n' "$BOT_TOKEN" |
                    curl -q --config - --fail --silent --show-error --max-time 20
            '''
        )

        Map updates = readJSON(text: response, returnPojo: true)
        Set<String> destinations = new LinkedHashSet<String>()

        for (def update : updates.result) {
            def incoming = update.message

            if (incoming?.chat?.type == 'private' && incoming.text == '/start') {
                destinations.add(incoming.chat.id.toString())
            }
        }

        if (destinations.size() != 1) {
            error('Expected exactly one private chat with a recent /start message')
        }

        String destination = destinations.iterator().next()

        withEnv([
            "TELEGRAM_DESTINATION=${destination}",
            "TELEGRAM_MESSAGE=${message}"
        ]) {
            sh(label: 'Send Telegram message', script: '''
                set +x
                printf 'url = "https://api.telegram.org/bot%s/sendMessage"\\n' "$BOT_TOKEN" |
                    curl -q --config - --fail --silent --show-error --max-time 20 \
                        --output /dev/null \
                        --data-urlencode "chat_id=$TELEGRAM_DESTINATION" \
                        --data-urlencode "text=$TELEGRAM_MESSAGE"
            ''')
        }
    }
}