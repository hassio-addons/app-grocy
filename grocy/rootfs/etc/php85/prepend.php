<?php

// Runs before Grocy. Grocy only reads text from the environment, but needs
// an array for this setting. It keeps settings that already have a value.
if (is_array($params = json_decode(getenv('GROCY_LABEL_PRINTER_PARAMS') ?: '', true))) {
    define('GROCY_LABEL_PRINTER_PARAMS', $params);
}
unset($params);
