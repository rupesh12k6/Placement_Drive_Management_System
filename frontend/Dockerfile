FROM nginx:alpine
ENV BACKEND_URL=http://host.docker.internal:10000
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY dist /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]

