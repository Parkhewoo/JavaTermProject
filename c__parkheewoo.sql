-- 기존 테이블 정리 (필요 시 실행)
drop table build_step;
drop table tetris_build;
drop table build_category;

-- 1. 빌드 분류 테이블 (1측)
create table build_category(
    category_id varchar(20) not null primary key,
    category_name varchar(50) not null,
    description varchar(200),
    created_at date
);

-- 2. 테트리스 빌드 테이블 (N측 / 1측)
create table tetris_build(
    build_id varchar(20) not null primary key,
    category_id varchar(20) not null,
    title varchar(100) not null,
    difficulty varchar(20) not null,
    key_sequence varchar(150) not null,
    summary varchar(500),
    created_at date,
    foreign key(category_id) references build_category(category_id),
    check (difficulty in ('초급', '중급', '고급'))
);

-- 3. 빌드 단계 테이블 (N측)
create table build_step(
    step_id varchar(20) not null primary key,
    build_id varchar(20) not null,
    step_no int not null,
    mino_type varchar(10) not null,
    rotation_dir varchar(20) not null,
    action_guide varchar(300) not null,
    foreign key(build_id) references tetris_build(build_id),
    check (step_no > 0),
    check (mino_type in ('I', 'O', 'T', 'S', 'Z', 'J', 'L')),
    check (rotation_dir in ('기본', '시계방향', '반시계방향', '180도'))
);

-- 빌드 분류 데이터 삽입
insert into build_category(category_id, category_name, description, created_at)
    values('cat01', '오프너', '초반 화력이나 T-스핀 셋업을 빠르게 만드는 시작 빌드', '26/12/01');

insert into build_category(category_id, category_name, description, created_at)
    values('cat02', 'T-스핀 셋업', 'T 미노 회전을 활용해 T-스핀 더블·트리플을 노리는 형태', '26/12/01');

insert into build_category(category_id, category_name, description, created_at)
    values('cat03', '스택/다운스택', '필드 높이를 안정적으로 유지하거나 구멍을 파내는 운영 빌드', '26/12/01');

-- 테트리스 빌드 데이터 삽입
insert into tetris_build(build_id, category_id, title, difficulty, key_sequence, summary, created_at)
    values('b01', 'cat01', 'DT 캐논', '고급', 'T -> L -> J -> S -> Z', '초반 T-스핀 더블 후 연속 T-스핀 트리플로 이어지는 공격형 오프너', '26/12/02');

insert into tetris_build(build_id, category_id, title, difficulty, key_sequence, summary, created_at)
    values('b02', 'cat02', 'LST 스택', '중급', 'L -> S -> T', 'L, S, T 미노 조합을 반복해 T-스핀 셋업을 만드는 구조', '26/12/02');

insert into tetris_build(build_id, category_id, title, difficulty, key_sequence, summary, created_at)
    values('b03', 'cat03', '9-0 스택', '초급', 'I / J / L / O / S / Z / T', '한쪽에 우물을 두고 나머지를 평탄하게 쌓아 테트리스를 노리는 기본형', '26/12/02');

-- 빌드 단계 데이터 삽입
insert into build_step(step_id, build_id, step_no, mino_type, rotation_dir, action_guide)
    values('s01', 'b01', 1, 'T', '기본', '중앙 부근에 T-스핀 더블용 홀 공간을 남기고 배치');

insert into build_step(step_id, build_id, step_no, mino_type, rotation_dir, action_guide)
    values('s02', 'b01', 2, 'L', '시계방향', '우측 돌출 지형을 만들어 회전 홈을 형성');

insert into build_step(step_id, build_id, step_no, mino_type, rotation_dir, action_guide)
    values('s03', 'b02', 1, 'L', '반시계방향', '좌측 또는 우측 벽 쪽에 L 미노를 세워 지지대 구성');

-- 조회 확인
select * from build_category;
select * from tetris_build;
select * from build_step;