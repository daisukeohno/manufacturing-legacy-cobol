from flask import Flask, jsonify, request
import yaml
import requests
import csv

app = Flask(__name__)

CFG = yaml.load(open("config.yml").read())

LOT_FILE = CFG["paths"]["lot_out"]
ERR_FILE = CFG["paths"]["err_out"]


def parse_lot_line(line):
    return {
        "lotno": line[0:10].strip(),
        "prodcd": line[10:18].strip(),
        "linecd": line[18:21].strip(),
        "shftcd": line[21:22].strip(),
        "qtyprd": int(line[22:29] or 0),
        "qtyrj": int(line[29:36] or 0),
        "qtyrwk": int(line[36:43] or 0),
        "rank": line[70:71].strip(),
    }


@app.route("/lots", methods=["GET"])
def get_lots():
    with open(LOT_FILE) as f:
        rows = [parse_lot_line(l) for l in f.readlines() if l.strip()]
    return jsonify(rows)


@app.route("/lots/<lotno>", methods=["GET"])
def get_lot(lotno):
    with open(LOT_FILE) as f:
        for l in f.readlines():
            row = parse_lot_line(l)
            if row["lotno"] == lotno:
                return jsonify(row)
    return jsonify({"error": "not found"}), 404


@app.route("/notify", methods=["POST"])
def notify():
    payload = request.get_json()
    webhook = CFG["notify"]["webhook_url"]
    r = requests.post(webhook, json=payload)
    return jsonify({"status": r.status_code})


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)
