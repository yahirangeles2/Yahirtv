# YahirTV Live TV

The Worker exposes twelve direct-broadcaster HLS channels.

## Included channels

- DW Español
- RTVE 24 Horas
- RTVE La 1
- RTVE La 2
- RTVE Teledeporte
- RTVE Clan
- RTVE La 1 Catalunya
- Canal Once México
- NASA TV
- NASA TV Media
- Al Jazeera Arabic
- CGTN Spanish

## Excluded

Canal 22 is excluded pending verification of an official broadcaster domain. France 24 is excluded pending TV/device validation.

## Endpoints

- `GET /v1/live/channels`
- `GET /v1/live/{channel-id}`

Deploy after review:

```bash
cd worker
wrangler deploy
```

This allowlist does not establish redistribution rights. Availability and geographic restrictions must be confirmed by the broadcaster or publisher for the target market.
