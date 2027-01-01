{{ if .ha_user }}
# Not every Home Assistant user has a username, those use the login of Grocy
map $http_x_remote_user_name $grocy_auth_class {
    default "Grocy\Middleware\Auth\ReverseProxyAuthMiddleware";
    ''      "Grocy\Middleware\Auth\DefaultAuthMiddleware";
}

{{ end }}
server {
    listen {{ .interface }}:{{ .port }} default_server;

    include /etc/nginx/includes/server_params.conf;

    # Home Assistant compresses for the browser, and would unpack this first.
    gzip off;

    allow   172.30.32.2;
    deny    all;

    location ~ \.php$ {
        fastcgi_pass ingress;
        fastcgi_read_timeout 900;
        fastcgi_split_path_info ^(.+\.php)(/.+)$;
        fastcgi_index index.php;

        {{ if .ha_user }}
        fastcgi_param GROCY_AUTH_CLASS $grocy_auth_class;
        # The Supervisor sets this header, and drops the ones visitors send
        fastcgi_param REMOTE_USER $http_x_remote_user_name;
        {{ else if .grocy_user }}
        fastcgi_param GROCY_AUTH_CLASS "Grocy\Middleware\Auth\ReverseProxyAuthMiddleware";
        fastcgi_param REMOTE_USER {{ .grocy_user }};
        {{ end }}
        {{ if or .ha_user .grocy_user }}
        # Not as a header, as visitors can send those themselves
        fastcgi_param GROCY_REVERSE_PROXY_AUTH_USE_ENV true;
        fastcgi_param GROCY_REVERSE_PROXY_AUTH_HEADER REMOTE_USER;
        {{ end }}

        fastcgi_param SCRIPT_FILENAME $document_root$fastcgi_script_name;
        include /etc/nginx/includes/fastcgi_params.conf;
    }
}
