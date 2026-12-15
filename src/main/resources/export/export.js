// The page of the export of On the Origin of Spawns. It reads window.ORIGIN_EXPORT from data.js, and it needs no
// library and no internet.
(function () {
	"use strict";
	var data = window.ORIGIN_EXPORT;
	var SVG = "http://www.w3.org/2000/svg";
	var CATEGORY_NAMES = {hot: "Hot", cold: "Cold", wet: "Wet", temperate: "Temperate", nether: "Nether", end: "End"};

	function element(tag, attributes, text) {
		var node = document.createElement(tag);
		for (var key in attributes || {}) {
			node.setAttribute(key, attributes[key]);
		}
		if (text !== undefined) {
			node.textContent = text;
		}
		return node;
	}

	function svg(tag, attributes) {
		var node = document.createElementNS(SVG, tag);
		for (var key in attributes || {}) {
			node.setAttribute(key, attributes[key]);
		}
		return node;
	}

	function day(value) {
		return "Day " + value;
	}

	// A line chart of values over days. Each point shows its line, day, and value under the mouse.
	function chart(days, lines, min, max, height, unit) {
		var width = 700;
		var left = 40;
		var top = 10;
		var plotWidth = width - left - 10;
		var plotHeight = height - top - 24;
		var root = svg("svg", {viewBox: "0 0 " + width + " " + height, "class": "chart"});
		var first = days[0];
		var last = days[days.length - 1];
		function x(d) {
			return left + (last === first ? 0 : (d - first) / (last - first) * plotWidth);
		}
		function y(v) {
			return top + plotHeight - (v - min) / (max - min) * plotHeight;
		}
		[min, (min + max) / 2, max].forEach(function (value) {
			root.appendChild(svg("line", {x1: left, x2: left + plotWidth, y1: y(value), y2: y(value),
				stroke: "#c9b995", "stroke-dasharray": "3 3"}));
			var label = svg("text", {x: left - 4, y: y(value) + 4, "text-anchor": "end", "font-size": 11,
				fill: "#8a7a62"});
			label.textContent = value + unit;
			root.appendChild(label);
		});
		[first, last].forEach(function (d) {
			var label = svg("text", {x: x(d), y: height - 6, "text-anchor": d === first ? "start" : "end",
				"font-size": 11, fill: "#8a7a62"});
			label.textContent = day(d);
			root.appendChild(label);
		});
		lines.forEach(function (line) {
			var points = line.values.map(function (v, i) {
				return x(days[i]) + "," + y(v);
			}).join(" ");
			root.appendChild(svg("polyline", {points: points, fill: "none", stroke: line.color, "stroke-width": 2}));
			line.values.forEach(function (v, i) {
				var dot = svg("circle", {cx: x(days[i]), cy: y(v), r: 3, fill: line.color});
				var title = svg("title");
				title.textContent = line.name + ", " + day(days[i]) + ": " + v + unit;
				dot.appendChild(title);
				root.appendChild(dot);
			});
		});
		return root;
	}

	function header() {
		document.getElementById("world").textContent = data.world;
		document.getElementById("day").textContent = day(data.day);
		document.title = "On the Origin of Spawns: " + data.world;
		document.getElementById("version").textContent = "On the Origin of Spawns " + data.version + ". Day "
			+ Math.max(0, data.firstDay) + " to day " + data.day + ".";
	}

	// The balance scale of the Red Queen: the beam tilts toward the side that leads, 30 degrees at most.
	function meter() {
		var box = document.getElementById("meter");
		var value = data.meter.value;
		var scale = svg("svg", {viewBox: "0 0 120 70", width: 120, height: 70});
		var angle = -Math.max(-100, Math.min(100, value)) / 100 * 30;
		scale.appendChild(svg("line", {x1: 60, y1: 20, x2: 60, y2: 64, stroke: "#3b2a1a", "stroke-width": 2}));
		scale.appendChild(svg("line", {x1: 44, y1: 64, x2: 76, y2: 64, stroke: "#3b2a1a", "stroke-width": 3}));
		var beam = svg("g", {transform: "rotate(" + angle + " 60 20)"});
		beam.appendChild(svg("line", {x1: 14, y1: 20, x2: 106, y2: 20, stroke: "#3b2a1a", "stroke-width": 3}));
		[14, 106].forEach(function (end) {
			beam.appendChild(svg("path", {d: "M" + (end - 10) + " 34 L" + end + " 20 L" + (end + 10) + " 34 Z",
				fill: "none", stroke: "#6f4d1b"}));
		});
		scale.appendChild(beam);
		box.appendChild(scale);
		var text = element("div");
		var sign = value > 0 ? "+" + value : String(value);
		var states = {even: "the race is even", mobs_lead: "the mobs lead, and adapt more slowly",
			players_lead: "the players lead, and the mobs adapt faster"};
		text.appendChild(element("h2", {}, "Red Queen meter: " + sign));
		text.appendChild(element("p", {}, "State: " + (states[data.meter.state] || data.meter.state) + "."));
		box.appendChild(text);
		if (data.meter.days.length > 1) {
			var holder = element("div", {style: "flex: 1"});
			holder.appendChild(chart(data.meter.days.map(function (p) { return p[0]; }), [{name: "Meter",
				color: "#8c2a1e", values: data.meter.days.map(function (p) { return p[1]; })}], -100, 100, 140, ""));
			box.appendChild(holder);
		}
	}

	function grid() {
		var holder = document.getElementById("grid");
		var cards = [];
		data.species.slice().sort(function (a, b) { return b.score - a.score || a.name.localeCompare(b.name); })
			.forEach(function (species) {
				var card = element("div", {"class": "card", tabindex: 0});
				card.appendChild(element("img", {src: species.face, alt: species.name}));
				card.appendChild(element("div", {}, species.name));
				card.appendChild(element("div", {"class": "score"}, "Change " + species.score + "%"));
				card.addEventListener("click", function () {
					cards.forEach(function (other) { other.classList.remove("open"); });
					card.classList.add("open");
					detail(species);
				});
				cards.push(card);
				holder.appendChild(card);
			});
		if (data.species.length === 0) {
			holder.appendChild(element("p", {"class": "faded"}, "No species has genes yet."));
		}
	}

	function detail(species) {
		var box = document.getElementById("detail");
		box.textContent = "";
		var head = element("div", {"class": "head"});
		head.appendChild(element("img", {"class": "face", src: species.face, alt: species.name}));
		var text = element("div");
		text.appendChild(element("h2", {}, species.name));
		text.appendChild(element("p", {}, "Main family: " + (species.mainFamily || "none") + "."));
		text.appendChild(element("p", {}, "Main gene: " + (species.mainGene || "none") + ". Change score: "
			+ species.score + "%."));
		head.appendChild(text);
		box.appendChild(head);
		var tabs = element("div", {"class": "tabs"});
		var plot = element("div");
		box.appendChild(tabs);
		box.appendChild(plot);
		var buttons = [];
		// The beak pools of a category of the finch show under the gene chart of their category. Each isle has a tab.
		var beaks = {};
		species.pools.forEach(function (pool) {
			if (pool.beak === "category") {
				beaks[pool.place.substring("beak:".length)] = pool;
			}
		});
		function beaksOf(pool) {
			if (pool.beak) {
				return null;
			}
			return pool.place === "global" ? beaks.global : pool.place.indexOf("local:") === 0 ? null : beaks[pool.category];
		}
		species.pools.forEach(function (pool) {
			if (pool.beak === "category") {
				return;
			}
			var label = pool.beak === "isle" ? pool.name : pool.place === "global" ? "All biomes"
				: pool.place.indexOf("local:") === 0 ? pool.name : CATEGORY_NAMES[pool.category] || pool.name;
			var button = element("button", {type: "button"}, label);
			button.addEventListener("click", function () {
				buttons.forEach(function (other) { other.classList.remove("open"); });
				button.classList.add("open");
				showPool(plot, pool, beaksOf(pool));
			});
			buttons.push(button);
			tabs.appendChild(button);
			var beakPool = beaksOf(pool);
			if (pool.place === species.mainPool || (beakPool && beakPool.place === species.mainPool)) {
				button.classList.add("open");
				showPool(plot, pool, beakPool);
			}
		});
		box.appendChild(element("h2", {style: "margin-top: 16px"}, "Family tree"));
		box.appendChild(tree(species.families));
		box.scrollIntoView({behavior: "smooth", block: "start"});
	}

	function showPool(plot, pool, beakPool) {
		plot.textContent = "";
		drawPool(plot, pool);
		if (beakPool) {
			drawPool(plot, beakPool);
		}
	}

	function drawPool(plot, pool) {
		var place = pool.name.charAt(0).toUpperCase() + pool.name.slice(1);
		plot.appendChild(element("p", {"class": "faded"}, place + ". Change score " + pool.score + "%."));
		plot.appendChild(chart(pool.days, pool.genes.map(function (gene) {
			return {name: gene.gene, color: gene.color, values: gene.values};
		}), 0, 100, 260, "%"));
		var legend = element("p", {"class": "legend"});
		pool.genes.forEach(function (gene) {
			var item = element("span");
			item.appendChild(element("i", {style: "background:" + gene.color}));
			item.appendChild(document.createTextNode(gene.gene));
			legend.appendChild(item);
		});
		plot.appendChild(legend);
	}

	// The family tree: each major family, then its minor families, then the hybrids, with the first day of each.
	function tree(families) {
		var root = element("div", {"class": "tree"});
		var list = element("ul");
		function item(family) {
			var li = element("li", {}, family.name);
			li.appendChild(element("span", {"class": "faded"}, family.day !== undefined ? ", first on day "
				+ family.day : ", not seen yet"));
			return li;
		}
		var majors = families.filter(function (f) { return f.kind === "pure"; });
		var minors = families.filter(function (f) { return f.kind === "minor"; });
		majors.forEach(function (major) {
			var li = item(major);
			var sub = element("ul");
			minors.filter(function (minor) { return minor.parent === major.key; })
				.forEach(function (minor) { sub.appendChild(item(minor)); });
			if (sub.childNodes.length > 0) {
				li.appendChild(sub);
			}
			list.appendChild(li);
		});
		var hybrids = families.filter(function (f) { return f.kind === "hybrid"; });
		if (hybrids.length > 0) {
			var li = element("li", {}, "Hybrids");
			var sub = element("ul");
			hybrids.forEach(function (hybrid) { sub.appendChild(item(hybrid)); });
			li.appendChild(sub);
			list.appendChild(li);
		}
		root.appendChild(list);
		return root;
	}

	function events() {
		var list = document.getElementById("events");
		data.events.forEach(function (event) {
			var li = element("li");
			li.appendChild(element("span", {"class": "day"}, day(event.day)));
			li.appendChild(document.createTextNode(event.text));
			list.appendChild(li);
		});
		if (data.events.length === 0) {
			list.appendChild(element("li", {"class": "faded"}, "No event yet."));
		}
	}

	function races() {
		var list = document.getElementById("race-list");
		data.races.forEach(function (race) {
			var row = element("div", {"class": "row"});
			row.appendChild(element("div", {"class": "text"}, race.killer + " against " + race.prey + ", "
				+ race.place + ". " + day(race.start) + (race.end >= 0 && race.end !== race.start ? " to day " + race.end : "")
				+ "."));
			if (race.leads.length > 1) {
				var holder = element("div", {style: "width: 280px"});
				holder.appendChild(chart(race.leads.map(function (p) { return p[0]; }), [{name: "Lead", color: "#8c2a1e",
					values: race.leads.map(function (p) { return p[1]; })}], -100, 100, 90, ""));
				row.appendChild(holder);
			}
			list.appendChild(row);
		});
		if (data.races.length === 0) {
			list.appendChild(element("p", {"class": "faded"}, "No arms race yet."));
		}
	}

	function bosses() {
		var list = document.getElementById("boss-list");
		data.bosses.forEach(function (fight) {
			var row = element("div", {"class": "row"});
			row.appendChild(element("span", {"class": "day"}, day(fight.day)));
			var text = element("div", {"class": "text"}, fight.boss + ", level " + fight.level + ". "
				+ (fight.genes.length ? "Genes: " + fight.genes.join(", ") + "." : "No genes."));
			if (fight.world) {
				text.appendChild(element("span", {"class": "gold"}, " World gene: " + fight.world + "."));
			}
			row.appendChild(text);
			row.appendChild(element("strong", {}, fight.result));
			list.appendChild(row);
		});
		if (data.bosses.length === 0) {
			list.appendChild(element("p", {"class": "faded"}, "No boss fight yet."));
		}
	}

	header();
	meter();
	grid();
	events();
	races();
	bosses();
}());
