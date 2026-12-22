FROM node AS build

WORKDIR /frontend

COPY package.json /frontend/

COPY package-lock.json /frontend/

RUN npm ci

COPY . /frontend/

RUN npm run build

FROM nginx:alpine 

COPY --from=build /frontend/dist /usr/share/nginx/html

COPY --from=build /frontend/default.conf /etc/nginx/conf.d/default.conf

EXPOSE 80




