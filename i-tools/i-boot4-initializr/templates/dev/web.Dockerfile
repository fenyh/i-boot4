ARG WEB_IMAGE=nginx:alpine
FROM ${WEB_IMAGE}
COPY dist/ /usr/share/nginx/html/
COPY nginx.conf /etc/nginx/conf.d/default.conf
